/**
 * Redis 增强全链路验证（需要在 Redis 已启用、演示数据刚重置后运行）：
 *   powershell -File scripts\start.ps1 -ResetData
 *   node scripts/redis-enhancement-test.mjs
 *
 * 覆盖：目录缓存命中与写后失效、登录 IP 限流、登录失败锁定、退出后令牌失效、
 *       账号停用即时吊销旧令牌、下单幂等（含并发重复请求）。
 * 注意：脚本会创建临时客户、订单并修改 / 还原一条服务价格；运行后建议重新 -ResetData。
 */
import { openRedisClient, probeRedis, flushNamespace, deleteByPattern } from './redis-helper.mjs';

const BASE = process.env.HAI_API_BASE || 'http://127.0.0.1:9000';
const results = [];
let failed = 0;

function check(condition, message, extra) {
  if (condition) {
    results.push(true);
    console.log(`  PASS  ${message}`);
  } else {
    failed++;
    results.push(false);
    console.error(`  FAIL  ${message}`, extra === undefined ? '' : JSON.stringify(extra).slice(0, 700));
  }
}

async function api(method, path, body, token, headers = {}) {
  const response = await fetch(BASE + path, {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...headers,
    },
    body: body === undefined ? undefined : JSON.stringify(body),
  });
  const text = await response.text();
  let json;
  try {
    json = JSON.parse(text);
  } catch {
    json = { code: response.status, message: text.slice(0, 300), data: null };
  }
  return { httpStatus: response.status, ...json };
}

async function ok(method, path, body, token, message, headers = {}) {
  const result = await api(method, path, body, token, headers);
  check(result.httpStatus === 200 && result.code === 200, message, result);
  return result.data;
}

function dateInShanghaiPlus(days) {
  const today = new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Shanghai' }).format(new Date());
  const d = new Date(`${today}T00:00:00Z`);
  d.setUTCDate(d.getUTCDate() + days);
  return d.toISOString().slice(0, 10);
}

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

function decodeJwt(token) {
  const part = token.split('.')[1];
  return JSON.parse(Buffer.from(part.replace(/-/g, '+').replace(/_/g, '/'), 'base64').toString('utf8'));
}

async function login(account, password = '123456') {
  return api('POST', '/api/auth/login', { account, password });
}

async function main() {
  const probe = await probeRedis();
  if (!probe.available) {
    console.error('Redis 不可用，无法运行 Redis 增强测试：', probe.error);
    process.exitCode = 1;
    return;
  }
  console.log(`Redis 可用：${probe.host}:${probe.port}，版本 ${probe.version || 'unknown'}`);
  const redis = await openRedisClient({ host: probe.host, port: probe.port, password: probe.password });

  try {
    await flushNamespace('yihu:', redis);
    // 清理可能仍留在兼容客户端里的固定窗口键，确保本脚本的限流断言互不影响
    await deleteByPattern(redis, 'yihu:gateway:login-rate:*');
    await deleteByPattern(redis, 'yihu:auth:login:fail:*');

    console.log('== 1. 服务目录缓存：命中、TTL 与写操作失效 ==');
    const firstService = await ok('GET', '/api/catalog/services/1', undefined, undefined, '首次读取服务 1（回源数据库并写缓存）');
    const secondService = await ok('GET', '/api/catalog/services/1', undefined, undefined, '再次读取服务 1（命中 Redis 缓存并反序列化）');
    check(firstService.name === secondService.name && Number(firstService.price) === Number(secondService.price), '缓存前后服务详情一致');
    let keys = await redis.command('KEYS', 'yihu:catalog:*');
    check(keys.includes('yihu:catalog:catalogServices::1'), 'Redis 中存在服务详情缓存键', keys);
    const serviceTtl = await redis.command('TTL', 'yihu:catalog:catalogServices::1');
    check(serviceTtl > 0 && serviceTtl <= 900, '服务详情缓存带合理 TTL', serviceTtl);

    const firstHome = await ok('GET', '/api/catalog/home', undefined, undefined, '首次读取首页聚合');
    const secondHome = await ok('GET', '/api/catalog/home', undefined, undefined, '再次读取首页聚合（命中缓存）');
    check(secondHome.categories.length === firstHome.categories.length && secondHome.featuredServices.length === firstHome.featuredServices.length, '首页聚合缓存反序列化后结构正确');
    keys = await redis.command('KEYS', 'yihu:catalog:*');
    check(keys.includes('yihu:catalog:catalogHome::home'), 'Redis 中存在首页聚合缓存键', keys);
    await ok('GET', '/api/catalog/services?categoryId=1&page=1&size=12', undefined, undefined, '查询服务列表（写列表缓存）');
    keys = await redis.command('KEYS', 'yihu:catalog:*');
    check(keys.some((key) => key.startsWith('yihu:catalog:catalogServices::[')), 'Redis 中存在服务列表缓存键', keys);
    await ok('GET', '/api/catalog/packages/1', undefined, undefined, '读取套餐详情（写套餐缓存）');
    const firstProduct = await ok('GET', '/api/catalog/products/1', undefined, undefined, '读取商品详情（写商品缓存）');
    await ok('GET', '/api/catalog/products/1', undefined, undefined, '再次读取商品详情（命中缓存）');
    check(Number(firstProduct.price) === 699, '商品详情缓存前后数据一致（轻便折叠轮椅 ¥699）', firstProduct);

    const adminLogin = await login('admin');
    check(adminLogin.code === 200, '管理员登录成功（用于缓存失效测试）', adminLogin);
    const adminToken = adminLogin.data.token;
    const originalService = await ok('GET', '/api/catalog/admin/services?keyword=油烟机拆洗&page=1&size=5', undefined, adminToken, '管理员读取服务 14 用于编辑测试');
    const svc = originalService.records.find((item) => item.id === 14);
    check(Boolean(svc), '找到服务 14 油烟机拆洗');
    if (svc) {
      const original = Number(svc.price);
      const payload = {
        categoryId: svc.categoryId, name: svc.name, subtitle: svc.subtitle, description: svc.description,
        price: original + 5, originalPrice: Number(svc.originalPrice), unit: svc.unit, duration: svc.duration,
        suitableFor: svc.suitableFor, serviceScope: svc.serviceScope, steps: svc.steps, coverKey: svc.coverKey,
        tags: svc.tags, rating: Number(svc.rating), status: svc.status, isFeatured: svc.isFeatured,
      };
      const updated = await ok('PUT', '/api/catalog/admin/services/14', payload, adminToken, '管理员将服务 14 价格临时提高 ¥5');
      check(Number(updated.price) === original + 5, '服务更新成功');
      keys = await redis.command('KEYS', 'yihu:catalog:*');
      check(!keys.some((key) => key.includes('catalogServices')), '服务写操作后服务列表 / 详情缓存全部失效', keys);
      check(!keys.includes('yihu:catalog:catalogHome::home'), '服务写操作后首页缓存失效', keys);
      const freshDetail = await ok('GET', '/api/catalog/services/14', undefined, undefined, '用户端立即读取到更新后的服务');
      check(Number(freshDetail.price) === original + 5, '用户端读取到最新价格而不是旧缓存');
      payload.price = original;
      await ok('PUT', '/api/catalog/admin/services/14', payload, adminToken, '恢复服务 14 原价');
      const restored = await ok('GET', '/api/catalog/services/14', undefined, undefined, '二次缓存失效后读取恢复价格');
      check(Number(restored.price) === original, '服务原价已恢复且缓存为最新值');
    }

    console.log('== 2. 登录 IP 限流与账号失败锁定 ==');
    await deleteByPattern(redis, 'yihu:gateway:login-rate:*');
    await deleteByPattern(redis, 'yihu:auth:login:fail:*');
    const rateLimit = Number(process.env.HAI_LOGIN_RATE_LIMIT || 30);
    const unique = Date.now().toString().slice(-7);
    let rateLimitedAt = -1;
    for (let i = 0; i <= rateLimit; i += 1) {
      const result = await login(`rl_${unique}_${i}`, 'wrong-password');
      if (result.httpStatus === 429 || result.code === 429) {
        rateLimitedAt = i + 1;
        break;
      }
    }
    check(rateLimitedAt === rateLimit + 1, `同一 IP 第 ${rateLimit + 1} 次登录请求触发 429 限流`, { rateLimit, rateLimitedAt });
    const limitedKeys = await redis.command('KEYS', 'yihu:gateway:login-rate:*');
    check(limitedKeys.length >= 1, 'Redis 中存在登录限流计数键', limitedKeys);

    await deleteByPattern(redis, 'yihu:gateway:login-rate:*');
    await deleteByPattern(redis, 'yihu:auth:login:fail:*');
    let fifthWasLocked = false;
    for (let i = 1; i <= 5; i += 1) {
      const result = await login('customer', 'wrong-password');
      if (i < 5) check(result.code === 400, `客户连续错误密码第 ${i} 次返回密码错误`, result);
      else fifthWasLocked = result.code === 429;
    }
    check(fifthWasLocked, '客户连续 5 次密码错误后返回 429 锁定');
    const lockedCorrect = await login('customer', '123456');
    check(lockedCorrect.code === 429, '锁定期间使用正确密码也被拦截', lockedCorrect);
    const failKey = 'yihu:auth:login:fail:customer';
    check(Number(await redis.command('EXISTS', failKey)) === 1, 'Redis 中存在 customer 登录失败计数键');
    const failTtl = await redis.command('TTL', failKey);
    check(failTtl > 0 && failTtl <= 600, '登录失败计数带 10 分钟级 TTL', failTtl);
    await redis.command('DEL', failKey);
    const afterUnlock = await login('customer', '123456');
    check(afterUnlock.code === 200, '清理失败计数后客户可以重新登录', afterUnlock);

    console.log('== 3. 退出撤销与账号停用即时吊销 ==');
    await deleteByPattern(redis, 'yihu:gateway:login-rate:*');
    const customerToken = afterUnlock.data.token;
    const customerId = afterUnlock.data.user.id;
    const logout = await api('POST', '/api/auth/logout', undefined, customerToken);
    check(logout.code === 200 && logout.data?.revoked === true, '客户退出登录后服务端返回 revoked=true', logout);
    const jwt = decodeJwt(customerToken);
    check(typeof jwt.jti === 'string' && jwt.jti.length > 10, '新签发 JWT 包含 jti', jwt);
    const revokedKey = `yihu:auth:revoked:${jwt.jti}`;
    check(Number(await redis.command('EXISTS', revokedKey)) === 1, '退出后 Redis 中存在 jti 撤销键');
    const revokedTtl = await redis.command('TTL', revokedKey);
    check(revokedTtl > 0 && revokedTtl <= 604800, '撤销键 TTL 不超过令牌有效期且大于 0', revokedTtl);
    const afterLogoutMe = await api('GET', '/api/auth/me', undefined, customerToken);
    check(afterLogoutMe.httpStatus === 401 && afterLogoutMe.code === 401, '退出后的旧令牌访问受保护接口返回 401', afterLogoutMe);
    const relogin = await login('customer');
    check(relogin.code === 200, '退出后重新登录成功', relogin);
    const freshToken = relogin.data.token;
    const freshMe = await api('GET', '/api/auth/me', undefined, freshToken);
    check(freshMe.code === 200, '重新登录后的新令牌可以正常访问', freshMe);

    const tempUsername = `redis_tmp_${unique}`;
    const tempPhone = `139${String(Date.now()).slice(-8)}`;
    const registered = await ok('POST', '/api/auth/register', {
      username: tempUsername, phone: tempPhone, password: '123456', nickname: 'Redis 测试客户',
    }, undefined, '注册临时客户用于账号停用测试');
    const tempUserId = registered.user.id;
    const tempToken = registered.token;
    check((await api('GET', '/api/auth/me', undefined, tempToken)).code === 200, '临时客户新令牌可访问');
    await ok('PATCH', `/api/auth/admin/users/${tempUserId}/status`, { status: 0 }, adminToken, '管理员停用临时客户');
    const afterDisable = await api('GET', '/api/auth/me', undefined, tempToken);
    check(afterDisable.httpStatus === 401 && afterDisable.code === 401, '账号被停用后旧令牌立即返回 401', afterDisable);
    const userRevokedKey = `yihu:auth:user-revoked:${tempUserId}`;
    check(Number(await redis.command('EXISTS', userRevokedKey)) === 1, 'Redis 中存在用户级旧令牌失效标记');
    const disabledLogin = await login(tempUsername);
    check(disabledLogin.code === 403, '停用账号无法重新登录', disabledLogin);
    await ok('PATCH', `/api/auth/admin/users/${tempUserId}/status`, { status: 1 }, adminToken, '管理员重新启用临时客户');
    const oldTokenAfterEnable = await api('GET', '/api/auth/me', undefined, tempToken);
    check(oldTokenAfterEnable.httpStatus === 401, '重新启用后停用前签发的旧令牌仍然失效', oldTokenAfterEnable);
    const enabledLogin = await login(tempUsername);
    check(enabledLogin.code === 200, '重新启用后新登录成功', enabledLogin);
    check((await api('GET', '/api/auth/me', undefined, enabledLogin.data.token)).code === 200, '重新启用后新令牌可访问');

    console.log('== 4. 下单幂等（顺序重复与并发重复） ==');
    await deleteByPattern(redis, 'yihu:gateway:login-rate:*');
    const orderLogin = await login('customer');
    check(orderLogin.code === 200, '客户登录用于下单幂等测试');
    const buyerToken = orderLogin.data.token;
    const buyerId = orderLogin.data.user.id;
    const addresses = await ok('GET', '/api/auth/addresses', undefined, buyerToken, '读取客户地址');
    const addressId = addresses[0].id;
    const orderCountBefore = (await ok('GET', '/api/trade/orders', undefined, buyerToken, '读取下单前订单数量')).length;
    const orderPayload = {
      directItem: { itemType: 'SERVICE', itemId: 4, quantity: 1 },
      addressId,
      appointmentDate: dateInShanghaiPlus(1),
      appointmentTime: '上午 08:00-12:00',
      familyMemberId: 1,
      serviceNote: 'Redis 幂等测试订单',
    };
    const keyA = `redis-idem-seq-${unique}`;
    const firstOrder = await api('POST', '/api/trade/orders', orderPayload, buyerToken, { 'Idempotency-Key': keyA });
    check(firstOrder.code === 200, '携带 Idempotency-Key 创建订单成功', firstOrder);
    const orderA = firstOrder.data;
    check(orderA.order.idempotencyKey === keyA, '订单已保存幂等键', orderA.order);
    const idemRedisKey = `yihu:trade:order:idem:${buyerId}:${keyA}`;
    check(Number(await redis.command('EXISTS', idemRedisKey)) === 1, 'Redis 中存在下单幂等占位键');
    const deadlineScore = await redis.command('ZSCORE', 'yihu:trade:unpaid', String(orderA.order.id));
    check(deadlineScore !== null && Number(deadlineScore) > Date.now(), '新订单已写入未支付到期 ZSET 且截止时间在未来', deadlineScore);

    const replay = await api('POST', '/api/trade/orders', orderPayload, buyerToken, { 'Idempotency-Key': keyA });
    check(replay.code === 200 && replay.data.order.id === orderA.order.id && replay.data.order.orderNo === orderA.order.orderNo, '相同幂等键重试返回同一笔订单', replay);

    const keyB = `redis-idem-concurrent-${unique}`;
    const [concurrentA, concurrentB] = await Promise.all([
      api('POST', '/api/trade/orders', orderPayload, buyerToken, { 'Idempotency-Key': keyB }),
      api('POST', '/api/trade/orders', orderPayload, buyerToken, { 'Idempotency-Key': keyB }),
    ]);
    check(concurrentA.code === 200 && concurrentB.code === 200, '两个并发相同幂等请求均返回成功', { concurrentA, concurrentB });
    check(concurrentA.data?.order.id === concurrentB.data?.order.id, '两个并发相同幂等请求返回同一笔订单', {
      a: concurrentA.data?.order.id, b: concurrentB.data?.order.id,
    });
    const orderB = concurrentA.data;
    const orderCountAfter = (await ok('GET', '/api/trade/orders', undefined, buyerToken, '读取下单后订单数量')).length;
    check(orderCountAfter === orderCountBefore + 2, '重试与并发重复请求没有产生额外订单（只新增 2 笔）', { before: orderCountBefore, after: orderCountAfter });

    for (const order of [orderA, orderB]) {
      await ok('POST', `/api/trade/orders/${order.order.id}/cancel`, { reason: 'Redis 幂等测试清理' }, buyerToken, `取消幂等测试订单 ${order.order.id}`);
      const removed = await redis.command('ZREM', 'yihu:trade:unpaid', String(order.order.id));
      check(Number(removed) === 0, `取消后订单 ${order.order.id} 已不在未支付 ZSET 中`);
    }
    const invalidKey = await api('POST', '/api/trade/orders', orderPayload, buyerToken, { 'Idempotency-Key': 'bad key!' });
    check(invalidKey.httpStatus === 200 && invalidKey.code === 400, '非法幂等键返回 400', invalidKey);
  } finally {
    await deleteByPattern(redis, 'yihu:gateway:login-rate:*').catch(() => {});
    await deleteByPattern(redis, 'yihu:auth:login:fail:*').catch(() => {});
    redis.close();
  }

  console.log(`\n===== Redis 增强测试完成：${results.filter(Boolean).length} 项通过，${failed} 项失败 =====`);
  if (failed > 0) process.exitCode = 1;
}

main().catch((error) => {
  console.error('\nRedis 增强测试执行中断：', error);
  process.exitCode = 1;
});
