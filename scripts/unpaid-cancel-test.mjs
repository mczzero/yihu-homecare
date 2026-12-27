/**
 * 未支付订单自动取消验证。
 * 需要以较短超时启动服务，例如：
 *   $env:HAI_UNPAID_TIMEOUT_SECONDS='8'
 *   $env:HAI_UNPAID_CLEANUP_INTERVAL_MS='1000'
 *   $env:HAI_UNPAID_CLEANUP_INITIAL_DELAY_MS='1500'
 *   $env:HAI_UNPAID_RECONCILE_INTERVAL_MS='1500'
 *   $env:HAI_UNPAID_RECONCILE_INITIAL_DELAY_MS='1500'
 *   powershell -File scripts/start.ps1 -ResetData        # Redis 启用：ZSET 快速通道
 *   powershell -File scripts/start.ps1 -ResetData -NoRedis  # 无 Redis：数据库扫描降级
 *   node scripts/unpaid-cancel-test.mjs
 * Redis 模式下可设置 HAI_EXPECT_REDIS=1 额外校验 ZSET 与移除逻辑。
 */
import { openRedisClient, probeRedis } from './redis-helper.mjs';

const BASE = process.env.HAI_API_BASE || 'http://127.0.0.1:9000';
const EXPECT_REDIS = process.env.HAI_EXPECT_REDIS === '1';
const results = [];
let failed = 0;

function check(condition, message, extra) {
  if (condition) {
    results.push(true);
    console.log(`  PASS  ${message}`);
  } else {
    failed++;
    console.error(`  FAIL  ${message}`, extra === undefined ? '' : JSON.stringify(extra).slice(0, 700));
  }
}

async function api(method, path, body, token) {
  const response = await fetch(BASE + path, {
    method,
    headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: `Bearer ${token}` } : {}) },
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

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

async function main() {
  let redis = null;
  if (EXPECT_REDIS) {
    const probe = await probeRedis();
    check(probe.available, 'Redis 可用（预期启用 Redis 快速通道）', probe);
    if (probe.available) {
      redis = await openRedisClient({ host: probe.host, port: probe.port, password: probe.password });
    }
  } else {
    console.log('当前按“无 Redis 数据库扫描降级模式”验证（未设置 HAI_EXPECT_REDIS=1）');
  }

  try {
    const loginRes = await api('POST', '/api/auth/login', { account: 'customer', password: '123456' });
    check(loginRes.code === 200, '客户登录成功', loginRes);
    const token = loginRes.data.token;
    const addresses = (await api('GET', '/api/auth/addresses', undefined, token)).data;
    const before = await api('GET', '/api/catalog/products/13');
    check(before.code === 200, '读取商品 13 初始库存成功', before);
    const stockBefore = before.data.stock;

    const created = await api('POST', '/api/trade/orders', {
      directItem: { itemType: 'PRODUCT', itemId: 13, quantity: 1 },
      addressId: addresses[0].id,
      serviceNote: '超时未支付自动取消测试订单',
    }, token);
    check(created.code === 200 && created.data.order.status === 'PENDING_PAYMENT', '创建一笔待支付商品订单', created);
    if (created.code !== 200) return;
    const orderId = created.data.order.id;

    const afterCreate = await api('GET', '/api/catalog/products/13');
    check(afterCreate.data.stock === stockBefore - 1, '下单后库存已原子预占 1 件', { stockBefore, stockAfter: afterCreate.data.stock });
    if (redis) {
      const score = await redis.command('ZSCORE', 'yihu:trade:unpaid', String(orderId));
      check(score !== null, '订单已写入 Redis 未支付到期 ZSET', { orderId, score });
    }

    const startedAt = Date.now();
    let current = null;
    for (let i = 0; i < 45; i += 1) {
      await sleep(700);
      const detail = await api('GET', `/api/trade/orders/${orderId}`, undefined, token);
      if (detail.code === 200) {
        current = detail.data;
        if (current.order.status !== 'PENDING_PAYMENT') break;
      }
    }
    const elapsed = ((Date.now() - startedAt) / 1000).toFixed(1);
    check(current?.order.status === 'CANCELLED', `未支付订单在约 ${elapsed}s 后被自动取消`, current?.order);
    check((current?.order.cancelReason || '').includes('超时未支付'), '取消原因包含“超时未支付”', current?.order.cancelReason);
    const logText = (current?.logs || []).map((log) => `${log.title}|${log.detail}|${log.operator}`).join('\n');
    check(logText.includes('订单已自动取消') && logText.includes('系统'), '订单时间线记录系统自动取消日志', logText.slice(-400));

    const afterCancel = await api('GET', '/api/catalog/products/13');
    check(afterCancel.data.stock === stockBefore, '自动取消后库存回补到原值', { stockBefore, stockAfter: afterCancel.data.stock });
    const payAfterCancel = await api('POST', `/api/trade/orders/${orderId}/pay`, { method: 'ALIPAY' }, token);
    check(payAfterCancel.code === 400, '已自动取消的订单不能再支付', payAfterCancel);
    if (redis) {
      const scoreAfter = await redis.command('ZSCORE', 'yihu:trade:unpaid', String(orderId));
      check(scoreAfter === null, '自动取消后订单已从 Redis 到期 ZSET 中移除', scoreAfter);
    }
  } finally {
    if (redis) redis.close();
  }

  console.log(`\n===== 未支付自动取消测试完成：${results.filter(Boolean).length} 项通过，${failed} 项失败 =====`);
  if (failed > 0) process.exitCode = 1;
}

main().catch((error) => {
  console.error('\n未支付自动取消测试执行中断：', error);
  process.exitCode = 1;
});
