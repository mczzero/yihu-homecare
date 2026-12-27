/**
 * 颐护到家 · 全链路冒烟测试
 * 使用方式：先启动全部后端服务，再执行 node scripts/smoke-test.mjs
 * 提示：脚本会创建测试订单、评价和管理员测试数据；需要恢复初始演示数据时，
 * 可停止服务、清空 data 目录后重新运行 start.ps1。
 */
const BASE = process.env.HAI_API_BASE || 'http://127.0.0.1:9000';
const results = [];
let failed = 0;

function check(condition, message, extra) {
  if (condition) {
    results.push({ ok: true, message });
    console.log(`  PASS  ${message}`);
  } else {
    failed++;
    results.push({ ok: false, message });
    console.error(`  FAIL  ${message}`, extra === undefined ? '' : JSON.stringify(extra).slice(0, 600));
  }
}

async function api(method, path, body, token) {
  const response = await fetch(BASE + path, {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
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

async function ok(method, path, body, token, message) {
  const result = await api(method, path, body, token);
  check(result.httpStatus === 200 && result.code === 200, message, result);
  return result.data;
}

function todayInShanghai() {
  return new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Shanghai' }).format(new Date());
}

function addDays(date, days) {
  const d = new Date(`${date}T00:00:00Z`);
  d.setUTCDate(d.getUTCDate() + days);
  return d.toISOString().slice(0, 10);
}

async function health(port) {
  try {
    const response = await fetch(`http://127.0.0.1:${port}/actuator/health`);
    const json = await response.json();
    return response.status === 200 && json.status === 'UP';
  } catch {
    return false;
  }
}

async function main() {
  console.log('== 1. 服务健康检查 ==');
  for (const [name, port] of [['gateway', 9000], ['auth', 9001], ['catalog', 9002], ['trade', 9003], ['care', 9004]]) {
    check(await health(port), `${name}:${port} 健康运行`);
  }

  console.log('== 2. 公开内容与网关鉴权 ==');
  const home = await ok('GET', '/api/catalog/home', undefined, undefined, '首页聚合接口可访问');
  check(home.categories.length >= 6, '首页返回至少 6 个服务分类');
  check(home.featuredServices.length >= 4, '首页返回推荐服务');
  check(home.packages.length >= 4, '首页返回康护套餐');
  const caregivers = await ok('GET', '/api/care/caregivers', undefined, undefined, '服务人员列表可访问');
  check(caregivers.length >= 6, '至少 6 位在岗服务人员');
  const initialReviews = await ok('GET', '/api/trade/reviews?itemType=SERVICE&itemId=1', undefined, undefined, '服务评价可公开查询');
  check(initialReviews.count >= 1 && initialReviews.average >= 4.5, '服务 1 存在真实演示评价');

  const guestCart = await api('GET', '/api/trade/cart');
  check(guestCart.httpStatus === 401, '未登录访问购物车返回 401');
  const customerLogin = await ok('POST', '/api/auth/login', { account: 'customer', password: '123456' }, undefined, '演示客户登录成功');
  const customerToken = customerLogin.token;
  check(customerLogin.user.role === 'CUSTOMER', '客户角色正确');
  const adminLogin = await ok('POST', '/api/auth/login', { account: 'admin', password: '123456' }, undefined, '演示管理员登录成功');
  const adminToken = adminLogin.token;
  const elderLogin = await ok('POST', '/api/auth/login', { account: 'elder01', password: '123456' }, undefined, '演示服务者王建国登录成功');
  const elderToken = elderLogin.token;
  check(elderLogin.user.role === 'STAFF', '服务者角色正确');

  const forbidden = await api('GET', '/api/admin/dashboard', undefined, customerToken);
  check(forbidden.httpStatus === 403 && forbidden.code === 403, '客户访问管理接口返回 403');

  console.log('== 3. 个人中心与购物车 ==');
  const me = await ok('GET', '/api/auth/me', undefined, customerToken, '获取当前用户信息');
  check(me.nickname === '林晓雨', '用户昵称正确');
  const addresses = await ok('GET', '/api/auth/addresses', undefined, customerToken, '读取地址簿');
  check(addresses.length >= 2, '演示客户有可用地址');
  const family = await ok('GET', '/api/auth/family', undefined, customerToken, '读取家庭成员健康档案');
  check(family.length >= 3, '演示客户有完整家庭健康档案');
  const cart0 = await ok('GET', '/api/trade/cart', undefined, customerToken, '读取初始预约清单');
  check(cart0.items.length >= 3, '购物车融合了服务、商品与套餐');

  const cartAdded = await ok('POST', '/api/trade/cart', { itemType: 'SERVICE', itemId: 2, quantity: 1 }, customerToken, '加入服务到预约清单');
  const addedLine = cartAdded.items.find((i) => i.itemType === 'SERVICE' && i.itemId === 2);
  check(Boolean(addedLine), '新加入的服务出现在清单中');
  const cartUpdated = await ok('PUT', `/api/trade/cart/${addedLine.id}`, { quantity: 2 }, customerToken, '修改预约数量');
  check(cartUpdated.items.find((i) => i.id === addedLine.id)?.quantity === 2, '预约数量更新成功');
  await ok('DELETE', `/api/trade/cart/${addedLine.id}`, undefined, customerToken, '移除预约清单项目');

  console.log('== 4. 主链路：下单 → 支付 → 派单 → 接单 → 服务 → 完成 → 评价 ==');
  const apptDate = addDays(todayInShanghai(), 1);
  const order1 = await ok('POST', '/api/trade/orders', {
    directItem: { itemType: 'SERVICE', itemId: 5, quantity: 1 },
    addressId: addresses[0].id,
    appointmentDate: apptDate,
    appointmentTime: '上午 08:00-12:00',
    familyMemberId: family[0].id,
    serviceNote: '冒烟测试预约：请提前十分钟联系',
  }, customerToken, '客户直接预约康复服务');
  check(order1.order.status === 'PENDING_PAYMENT', '新订单为待支付');
  check(order1.items.length === 1 && Number(order1.order.payableAmount) === 228, '订单金额按目录实时计算');
  const order1Id = order1.order.id;

  const paid1 = await ok('POST', `/api/trade/orders/${order1Id}/pay`, { method: 'ALIPAY' }, customerToken, '支付宝模拟支付成功');
  check(paid1.order.status === 'PAID', '支付后订单变为待派单');

  const dashboard0 = await ok('GET', '/api/admin/dashboard', undefined, adminToken, '管理员读取经营看板');
  check(dashboard0.trend.length === 14, '看板返回近 14 天趋势');
  check(dashboard0.staff.length >= 3 && dashboard0.statuses.length >= 3, '看板包含服务者排行与订单状态分布');

  const dispatched = await ok('POST', `/api/trade/admin/orders/${order1Id}/dispatch`, { caregiverId: 4 }, adminToken, '管理员派单给王建国');
  check(dispatched.order.status === 'ASSIGNED' && dispatched.order.caregiverName === '王建国', '派单后订单状态与服务者正确');
  check(dispatched.assignment?.assignment?.status === 'ASSIGNED', '履约服务同步生成派单');

  const staffOverview = await ok('GET', '/api/care/staff/overview', undefined, elderToken, '服务者读取工作台');
  check(staffOverview.assignments.some((a) => a.orderId === order1Id), '新派单出现在服务者工作台');

  const myAssignments = staffOverview.assignments.filter((a) => a.orderId === order1Id);
  const assignment1 = myAssignments[0];
  const accepted = await ok('POST', `/api/care/staff/assignments/${assignment1.id}/accept`, undefined, elderToken, '服务者确认接单');
  check(accepted.status === 'ACCEPTED', '接单后派单状态为已接单');
  const started = await ok('POST', `/api/care/staff/assignments/${assignment1.id}/start`, undefined, elderToken, '服务者开始服务');
  check(started.status === 'STARTED', '开始服务后派单状态为服务中');
  const inServiceOrder = await ok('GET', `/api/trade/orders/${order1Id}`, undefined, customerToken, '客户查看服务中订单');
  check(inServiceOrder.order.status === 'IN_SERVICE', '交易订单同步为服务中');

  const completed = await ok('POST', `/api/care/staff/assignments/${assignment1.id}/complete`, {
    summary: '冒烟测试：完成居家康复评估与训练，家属掌握了家庭训练要点。',
    vitalSigns: '血压 126/78 mmHg，心率 76 次/分',
    healthObservation: '训练过程顺利，无明显不适',
    advice: '每日进行两组家庭训练，一周后复评',
    actualDuration: 58,
  }, elderToken, '服务者提交完整服务记录并完成');
  check(completed.assignment.status === 'COMPLETED' && completed.record.summary.includes('冒烟测试'), '服务记录已保存');
  const finishedOrder = await ok('GET', `/api/trade/orders/${order1Id}`, undefined, customerToken, '客户查看已完成订单');
  check(finishedOrder.order.status === 'COMPLETED', '交易订单同步为已完成');
  check(finishedOrder.assignment?.record?.summary?.includes('冒烟测试'), '客户订单详情可查看服务记录');

  const review = await ok('POST', `/api/trade/orders/${order1Id}/review`, {
    rating: 5,
    content: '冒烟测试评价：服务很专业，沟通细致，居家训练指导清晰。',
    tags: '专业细致,耐心讲解',
  }, customerToken, '客户对已完成订单发表评价');
  check(review.rating === 5, '评价已保存');
  const reviewedOrder = await ok('GET', `/api/trade/orders/${order1Id}`, undefined, customerToken, '查看评价后的订单');
  check(reviewedOrder.order.reviewed === 1, '订单标记为已评价');
  const duplicateReview = await api('POST', `/api/trade/orders/${order1Id}/review`, {
    rating: 5, content: '重复评价应该被拦截，不能再次提交。', tags: '',
  }, customerToken);
  check(duplicateReview.code === 409, '同一订单重复评价被拦截');

  console.log('== 5. 服务退款：申请 → 驳回 → 再次申请 → 通过 ==');
  const order2 = await ok('POST', '/api/trade/orders', {
    directItem: { itemType: 'SERVICE', itemId: 4, quantity: 1 },
    addressId: addresses[0].id,
    appointmentDate: apptDate,
    appointmentTime: '下午 14:00-18:00',
    familyMemberId: family[2].id,
    serviceNote: '退款流程测试订单',
  }, customerToken, '创建第二笔预约订单');
  const order2Id = order2.order.id;
  await ok('POST', `/api/trade/orders/${order2Id}/pay`, { method: 'WECHAT' }, customerToken, '第二笔订单支付成功');
  const refunding = await ok('POST', `/api/trade/orders/${order2Id}/refund`, { reason: '冒烟测试：计划变更，申请退款' }, customerToken, '客户提交退款申请');
  check(refunding.order.status === 'REFUNDING', '订单进入退款审核中');
  const rejected = await ok('POST', `/api/trade/admin/orders/${order2Id}/refund/reject`, { remark: '冒烟测试：先驳回，客户可再次申请' }, adminToken, '管理员驳回一次退款申请');
  check(rejected.order.status === 'PAID', '驳回后恢复到原支付状态');
  await ok('POST', `/api/trade/orders/${order2Id}/refund`, { reason: '冒烟测试：再次申请退款' }, customerToken, '客户再次提交退款申请');
  const approved = await ok('POST', `/api/trade/admin/orders/${order2Id}/refund/approve`, { remark: '冒烟测试：同意退款' }, adminToken, '管理员通过退款申请');
  check(approved.order.status === 'REFUNDED', '退款通过后订单状态为已退款');

  console.log('== 6. 实物商品：库存预占与退款回补 ==');
  const stockBefore = (await ok('GET', '/api/catalog/products/13', undefined, undefined, '读取商品 13 初始库存')).stock;
  const goodsOrder = await ok('POST', '/api/trade/orders', {
    directItem: { itemType: 'PRODUCT', itemId: 13, quantity: 2 },
    addressId: addresses[0].id,
    serviceNote: '冒烟测试商品订单',
  }, customerToken, '仅预约实物商品无需上门时间');
  check(goodsOrder.order.orderType === 'PRODUCT' && goodsOrder.order.appointmentDate === null, '纯商品订单类型与时效正确');
  const stockReserved = (await ok('GET', '/api/catalog/products/13', undefined, undefined, '下单后读取库存')).stock;
  check(stockReserved === stockBefore - 2, '下单时预占 2 件库存');
  await ok('POST', `/api/trade/orders/${goodsOrder.order.id}/pay`, { method: 'ALIPAY' }, customerToken, '商品订单支付成功');
  await ok('POST', `/api/trade/orders/${goodsOrder.order.id}/refund`, { reason: '冒烟测试：商品退款' }, customerToken, '商品订单申请退款');
  const goodsRefund = await ok('POST', `/api/trade/admin/orders/${goodsOrder.order.id}/refund/approve`, { remark: '冒烟测试：退款并回补库存' }, adminToken, '管理员通过商品退款');
  check(goodsRefund.order.status === 'REFUNDED', '商品订单退款成功');
  const stockRestored = (await ok('GET', '/api/catalog/products/13', undefined, undefined, '退款后读取库存')).stock;
  check(stockRestored === stockBefore, '退款审核通过后库存回补到原值');

  console.log('== 7. 后台管理：服务 CRUD、服务者新增与启停、评价、用户 ==');
  const servicePayload = {
    categoryId: 1, name: '冒烟测试服务', subtitle: '自动化测试创建',
    description: '该服务由自动化冒烟测试创建，用于验证管理端完整的新增、编辑与上下架流程。',
    price: 9.9, originalPrice: 19.9, unit: '次', duration: 30,
    suitableFor: '仅用于测试', serviceScope: '流程测试', steps: '创建|编辑|下架',
    coverKey: 'followup', tags: '测试,勿拍', status: 1, isFeatured: 0,
  };
  const createdService = await ok('POST', '/api/catalog/admin/services', servicePayload, adminToken, '管理员新增服务');
  const updatedService = await ok('PUT', `/api/catalog/admin/services/${createdService.id}`, { ...servicePayload, name: '冒烟测试服务（已编辑）', price: 19.9 }, adminToken, '管理员编辑服务');
  check(updatedService.name.includes('已编辑') && Number(updatedService.price) === 19.9, '服务编辑已生效');
  const offShelf = await ok('PATCH', `/api/catalog/admin/services/${createdService.id}/status`, { status: 0 }, adminToken, '管理员下架测试服务');
  check(offShelf.status === 0, '服务下架成功');
  const hiddenService = await api('GET', `/api/catalog/services/${createdService.id}`);
  check(hiddenService.code === 404, '下架服务不再对用户可见');

  const suffix = String(Date.now()).slice(-6);
  const staffUsername = `test_cg_${suffix}`;
  const staffPhone = `139${String(Date.now()).slice(-8)}`;
  const createdCaregiver = await ok('POST', '/api/care/admin/caregivers', {
    name: '冒烟测试护理师', title: '护士', specialties: '术后护理,健康宣教',
    tags: '测试账号,仅用于冒烟测试', certifications: '护士执业证',
    intro: '由自动化冒烟测试创建的服务人员档案，用于验证新增、编辑与启停流程。',
    years: 5, avatarColor: '#DCEBE4', username: staffUsername, phone: staffPhone, password: '123456',
  }, adminToken, '管理员新增服务者并同步创建登录账号');
  const newStaffLogin = await ok('POST', '/api/auth/login', { account: staffUsername, password: '123456' }, undefined, '新服务者账号可登录');
  check(newStaffLogin.user.role === 'STAFF', '新账号角色为服务者');
  const editedCaregiver = await ok('PUT', `/api/care/admin/caregivers/${createdCaregiver.id}`, {
    name: '冒烟测试护理师', title: '主管护师', specialties: '术后护理,健康宣教',
    tags: '测试账号,仅用于冒烟测试', certifications: '护士执业证,健康管理师证',
    intro: '由自动化冒烟测试创建的服务人员档案，用于验证新增、编辑与启停流程。',
    years: 6, avatarColor: '#DCEBE4',
  }, adminToken, '管理员编辑服务者资料');
  check(editedCaregiver.title === '主管护师' && editedCaregiver.years === 6, '服务者编辑已生效');
  const pausedCaregiver = await ok('PATCH', `/api/care/admin/caregivers/${createdCaregiver.id}/status`, { status: 0 }, adminToken, '管理员暂停服务者接单');
  check(pausedCaregiver.status === 0, '服务者已暂停接单');
  const pausedLogin = await api('POST', '/api/auth/login', { account: staffUsername, password: '123456' });
  check(pausedLogin.code === 403, '暂停接单后账号登录被拦截');

  const usersPage = await ok('GET', '/api/auth/admin/users?page=1&size=5', undefined, adminToken, '管理员分页查看用户');
  check(usersPage.total >= 11 && usersPage.records.length === 5, '用户列表与分页正常');
  const adminReviews = await ok('GET', '/api/trade/admin/reviews?page=1&size=10', undefined, adminToken, '管理员查看评价列表');
  check(adminReviews.total >= 9, '评价列表包含新增评价');
  const firstReview = adminReviews.records[0];
  const replied = await ok('PUT', `/api/trade/admin/reviews/${firstReview.id}/reply`, { reply: '感谢您的反馈，冒烟测试回复成功。' }, adminToken, '管理员回复评价');
  check(replied.reply.includes('冒烟测试回复成功'), '评价回复已保存');

  console.log('== 8. 最终看板 ==');
  const dashboard = await ok('GET', '/api/admin/dashboard', undefined, adminToken, '最终经营看板可读取');
  check(dashboard.summary.totalOrders >= 23, '新订单已计入看板');
  check(dashboard.recentOrders.length >= 1 && dashboard.categories.length >= 2, '看板近期订单与品类分布有数据');

  console.log(`\n===== 冒烟测试完成：${results.filter((r) => r.ok).length} 项通过，${failed} 项失败 =====`);
  if (failed > 0) {
    process.exitCode = 1;
  }
}

main().catch((err) => {
  console.error('\n冒烟测试执行中断：', err);
  process.exitCode = 1;
});
