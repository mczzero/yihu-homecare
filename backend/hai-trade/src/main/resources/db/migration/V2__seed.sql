INSERT INTO care_order (id, order_no, user_id, user_name, order_type, status, address_id, address_text, contact_name, contact_phone, appointment_date, appointment_time, family_member_id, patient_name, items_amount, payable_amount, paid_method, paid_at, caregiver_id, caregiver_name, created_at, updated_at) VALUES
(1, 'YH-DEMO-0001', 2, '林晓雨', 'MIXED', 'COMPLETED', 2, '湖北省 武汉市 武昌区 中南路街道 梅苑小区 6 栋 1 单元 302 室', '林建国', '13800000002', DATEADD('DAY', -1, CURRENT_DATE), '上午 08:00-12:00', 2, '林建国', 227.00, 227.00, 'WECHAT', DATEADD('DAY', -2, CURRENT_TIMESTAMP), 1, '林芷若', DATEADD('DAY', -2, CURRENT_TIMESTAMP), DATEADD('DAY', -1, CURRENT_TIMESTAMP)),
(2, 'YH-DEMO-0002', 2, '林晓雨', 'SERVICE', 'IN_SERVICE', 1, '湖北省 武汉市 洪山区 珞南街道 街道口·春晓花园 3 栋 2 单元 1202 室', '林晓雨', '13800000001', CURRENT_DATE, '下午 14:00-18:00', 1, '林晓雨', 399.00, 399.00, 'ALIPAY', DATEADD('HOUR', -2, CURRENT_TIMESTAMP), 5, '苏小满', DATEADD('HOUR', -3, CURRENT_TIMESTAMP), DATEADD('HOUR', -1, CURRENT_TIMESTAMP)),
(3, 'YH-DEMO-0003', 2, '林晓雨', 'SERVICE', 'ASSIGNED', 2, '湖北省 武汉市 武昌区 中南路街道 梅苑小区 6 栋 1 单元 302 室', '林建国', '13800000002', DATEADD('DAY', 1, CURRENT_DATE), '上午 08:00-12:00', 2, '林建国', 198.00, 198.00, 'WECHAT', DATEADD('HOUR', -4, CURRENT_TIMESTAMP), 4, '王建国', DATEADD('HOUR', -5, CURRENT_TIMESTAMP), DATEADD('HOUR', -3, CURRENT_TIMESTAMP)),
(4, 'YH-DEMO-0004', 2, '林晓雨', 'SERVICE', 'PAID', 1, '湖北省 武汉市 洪山区 珞南街道 街道口·春晓花园 3 栋 2 单元 1202 室', '林晓雨', '13800000001', DATEADD('DAY', 1, CURRENT_DATE), '下午 14:00-18:00', 3, '周秀兰', 128.00, 128.00, 'ALIPAY', DATEADD('HOUR', -6, CURRENT_TIMESTAMP), NULL, NULL, DATEADD('HOUR', -7, CURRENT_TIMESTAMP), DATEADD('HOUR', -5, CURRENT_TIMESTAMP)),
(5, 'YH-DEMO-0005', 2, '林晓雨', 'SERVICE', 'PENDING_PAYMENT', 1, '湖北省 武汉市 洪山区 珞南街道 街道口·春晓花园 3 栋 2 单元 1202 室', '林晓雨', '13800000001', DATEADD('DAY', 2, CURRENT_DATE), '上午 08:00-12:00', 1, '林晓雨', 268.00, 268.00, NULL, NULL, NULL, NULL, DATEADD('MINUTE', -30, CURRENT_TIMESTAMP), DATEADD('MINUTE', -30, CURRENT_TIMESTAMP)),
(6, 'YH-DEMO-0006', 9, '张伟', 'SERVICE', 'COMPLETED', 3, '湖北省 武汉市 江汉区 常青街道 常青花园 5 区 12 栋 501 室', '张伟', '13800000021', DATEADD('DAY', -2, CURRENT_DATE), '上午 08:00-12:00', 4, '张桂英', 228.00, 228.00, 'WECHAT', DATEADD('DAY', -3, CURRENT_TIMESTAMP), 2, '周明远', DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('DAY', -2, CURRENT_TIMESTAMP)),
(7, 'YH-DEMO-0007', 10, '刘芳', 'SERVICE', 'COMPLETED', 4, '湖北省 武汉市 汉阳区 琴断口街道 金龙花园 2 栋 1803 室', '刘芳', '13800000022', DATEADD('DAY', -1, CURRENT_DATE), '上午 08:00-12:00', NULL, '刘芳', 168.00, 168.00, 'ALIPAY', DATEADD('DAY', -2, CURRENT_TIMESTAMP), 4, '王建国', DATEADD('DAY', -2, CURRENT_TIMESTAMP), DATEADD('DAY', -1, CURRENT_TIMESTAMP)),
(8, 'YH-DEMO-0008', 9, '张伟', 'SERVICE', 'REFUNDING', 3, '湖北省 武汉市 江汉区 常青街道 常青花园 5 区 12 栋 501 室', '张伟', '13800000021', DATEADD('DAY', 1, CURRENT_DATE), '上午 08:00-12:00', 4, '张桂英', 129.00, 129.00, 'WECHAT', DATEADD('DAY', -1, CURRENT_TIMESTAMP), 5, '苏小满', DATEADD('DAY', -2, CURRENT_TIMESTAMP), DATEADD('HOUR', -1, CURRENT_TIMESTAMP)),
(9, 'YH-DEMO-0009', 10, '刘芳', 'PRODUCT', 'REFUNDED', 4, '湖北省 武汉市 汉阳区 琴断口街道 金龙花园 2 栋 1803 室', '刘芳', '13800000022', NULL, NULL, NULL, '刘芳', 199.00, 199.00, 'ALIPAY', DATEADD('DAY', -4, CURRENT_TIMESTAMP), NULL, NULL, DATEADD('DAY', -4, CURRENT_TIMESTAMP), DATEADD('DAY', -3, CURRENT_TIMESTAMP)),
(10, 'YH-DEMO-0010', 11, '陈宇', 'SERVICE', 'CANCELLED', NULL, '湖北省 武汉市 青山区 红钢城街道 青城国际 3 栋 901 室', '陈宇', '13800000023', DATEADD('DAY', -3, CURRENT_DATE), '上午 08:00-12:00', NULL, '陈宇', 498.00, 498.00, NULL, NULL, NULL, NULL, DATEADD('DAY', -5, CURRENT_TIMESTAMP), DATEADD('DAY', -4, CURRENT_TIMESTAMP)),
(11, 'YH-DEMO-0011', 2, '林晓雨', 'SERVICE', 'COMPLETED', 2, '湖北省 武汉市 武昌区 中南路街道 梅苑小区 6 栋 1 单元 302 室', '林建国', '13800000002', DATEADD('DAY', -4, CURRENT_DATE), '上午 08:00-12:00', 2, '林建国', 188.00, 188.00, 'WECHAT', DATEADD('DAY', -5, CURRENT_TIMESTAMP), 6, '许安然', DATEADD('DAY', -5, CURRENT_TIMESTAMP), DATEADD('DAY', -4, CURRENT_TIMESTAMP)),
(12, 'YH-DEMO-0012', 9, '张伟', 'PACKAGE', 'COMPLETED', 3, '湖北省 武汉市 江汉区 常青街道 常青花园 5 区 12 栋 501 室', '张伟', '13800000021', DATEADD('DAY', -5, CURRENT_DATE), '上午 08:00-12:00', 4, '张桂英', 1680.00, 1680.00, 'ALIPAY', DATEADD('DAY', -6, CURRENT_TIMESTAMP), 4, '王建国', DATEADD('DAY', -6, CURRENT_TIMESTAMP), DATEADD('DAY', -5, CURRENT_TIMESTAMP)),
(13, 'YH-DEMO-0013', 10, '刘芳', 'PACKAGE', 'COMPLETED', 4, '湖北省 武汉市 汉阳区 琴断口街道 金龙花园 2 栋 1803 室', '刘芳', '13800000022', DATEADD('DAY', -5, CURRENT_DATE), '上午 08:00-12:00', NULL, '刘芳', 799.00, 799.00, 'WECHAT', DATEADD('DAY', -6, CURRENT_TIMESTAMP), 1, '林芷若', DATEADD('DAY', -6, CURRENT_TIMESTAMP), DATEADD('DAY', -5, CURRENT_TIMESTAMP)),
(14, 'YH-DEMO-0014', 11, '陈宇', 'SERVICE', 'COMPLETED', NULL, '湖北省 武汉市 青山区 红钢城街道 青城国际 3 栋 901 室', '陈宇', '13800000023', DATEADD('DAY', -6, CURRENT_DATE), '下午 14:00-18:00', NULL, '陈宇', 258.00, 258.00, 'ALIPAY', DATEADD('DAY', -7, CURRENT_TIMESTAMP), 2, '周明远', DATEADD('DAY', -7, CURRENT_TIMESTAMP), DATEADD('DAY', -6, CURRENT_TIMESTAMP)),
(15, 'YH-DEMO-0015', 2, '林晓雨', 'SERVICE', 'COMPLETED', 1, '湖北省 武汉市 洪山区 珞南街道 街道口·春晓花园 3 栋 2 单元 1202 室', '林晓雨', '13800000001', DATEADD('DAY', -6, CURRENT_DATE), '下午 14:00-18:00', 1, '林晓雨', 129.00, 129.00, 'WECHAT', DATEADD('DAY', -7, CURRENT_TIMESTAMP), 5, '苏小满', DATEADD('DAY', -7, CURRENT_TIMESTAMP), DATEADD('DAY', -6, CURRENT_TIMESTAMP)),
(16, 'YH-DEMO-0016', 2, '林晓雨', 'PRODUCT', 'PAID', 1, '湖北省 武汉市 洪山区 珞南街道 街道口·春晓花园 3 栋 2 单元 1202 室', '林晓雨', '13800000001', NULL, NULL, NULL, '林晓雨', 699.00, 699.00, 'ALIPAY', DATEADD('HOUR', -3, CURRENT_TIMESTAMP), NULL, NULL, DATEADD('HOUR', -4, CURRENT_TIMESTAMP), DATEADD('HOUR', -3, CURRENT_TIMESTAMP)),
(17, 'YH-DEMO-0017', 9, '张伟', 'PRODUCT', 'ASSIGNED', 3, '湖北省 武汉市 江汉区 常青街道 常青花园 5 区 12 栋 501 室', '张伟', '13800000021', DATEADD('DAY', 2, CURRENT_DATE), '上午 08:00-12:00', NULL, '张桂英', 2680.00, 2680.00, 'WECHAT', DATEADD('DAY', -1, CURRENT_TIMESTAMP), 4, '王建国', DATEADD('DAY', -2, CURRENT_TIMESTAMP), DATEADD('DAY', -1, CURRENT_TIMESTAMP)),
(18, 'YH-DEMO-0018', 10, '刘芳', 'PRODUCT', 'COMPLETED', 4, '湖北省 武汉市 汉阳区 琴断口街道 金龙花园 2 栋 1803 室', '刘芳', '13800000022', NULL, NULL, NULL, '刘芳', 256.00, 256.00, 'ALIPAY', DATEADD('DAY', -2, CURRENT_TIMESTAMP), NULL, NULL, DATEADD('DAY', -2, CURRENT_TIMESTAMP), DATEADD('DAY', -1, CURRENT_TIMESTAMP)),
(19, 'YH-DEMO-0019', 11, '陈宇', 'SERVICE', 'COMPLETED', NULL, '湖北省 武汉市 青山区 红钢城街道 青城国际 3 栋 901 室', '陈宇', '13800000023', CURRENT_DATE, '下午 14:00-18:00', NULL, '陈宇', 128.00, 128.00, 'ALIPAY', DATEADD('HOUR', -5, CURRENT_TIMESTAMP), 6, '许安然', DATEADD('HOUR', -6, CURRENT_TIMESTAMP), DATEADD('HOUR', -1, CURRENT_TIMESTAMP)),
(20, 'YH-DEMO-0020', 10, '刘芳', 'PACKAGE', 'PENDING_PAYMENT', 4, '湖北省 武汉市 汉阳区 琴断口街道 金龙花园 2 栋 1803 室', '刘芳', '13800000022', DATEADD('DAY', 3, CURRENT_DATE), '上午 08:00-12:00', NULL, '刘芳', 1980.00, 1980.00, NULL, NULL, NULL, NULL, DATEADD('MINUTE', -15, CURRENT_TIMESTAMP), DATEADD('MINUTE', -15, CURRENT_TIMESTAMP));

UPDATE care_order SET completed_at = DATEADD('DAY', -1, CURRENT_TIMESTAMP) WHERE id = 1;
UPDATE care_order SET completed_at = DATEADD('DAY', -2, CURRENT_TIMESTAMP) WHERE id = 6;
UPDATE care_order SET completed_at = DATEADD('DAY', -1, CURRENT_TIMESTAMP) WHERE id = 7;
UPDATE care_order SET completed_at = DATEADD('DAY', -4, CURRENT_TIMESTAMP) WHERE id = 11;
UPDATE care_order SET completed_at = DATEADD('DAY', -5, CURRENT_TIMESTAMP) WHERE id IN (12, 13);
UPDATE care_order SET completed_at = DATEADD('DAY', -6, CURRENT_TIMESTAMP) WHERE id IN (14, 15);
UPDATE care_order SET completed_at = DATEADD('DAY', -1, CURRENT_TIMESTAMP) WHERE id = 18;
UPDATE care_order SET completed_at = DATEADD('HOUR', -1, CURRENT_TIMESTAMP) WHERE id = 19;
UPDATE care_order SET reviewed = 1 WHERE id IN (1, 6, 7, 11, 12, 13, 14, 15);

UPDATE care_order SET refund_reason = '家人临时安排了其他时间，希望改期或退款', refund_prev_status = 'ASSIGNED', refund_requested_at = DATEADD('HOUR', -1, CURRENT_TIMESTAMP) WHERE id = 8;
UPDATE care_order SET refund_reason = '型号选购不合适', refund_prev_status = 'PAID', refund_remark = '已同意退款，商品未发出，退款将原路退回', refund_requested_at = DATEADD('DAY', -4, CURRENT_TIMESTAMP), refunded_at = DATEADD('DAY', -3, CURRENT_TIMESTAMP) WHERE id = 9;
UPDATE care_order SET cancel_reason = '行程变更，暂时不需要收纳服务', cancelled_at = DATEADD('DAY', -4, CURRENT_TIMESTAMP) WHERE id = 10;

UPDATE care_order SET health_snapshot = '姓名：林建国｜关系：父亲｜性别：男｜年龄：68岁｜过敏史：青霉素过敏｜既往病史：高血压 10 年、2 型糖尿病、右膝关节置换术后 3 周｜行动能力：需助行器短距离行走｜照护备注：夜间起夜需陪同；低盐低糖饮食；伤口敷料保持干燥' WHERE id IN (1, 3, 11);
UPDATE care_order SET health_snapshot = '姓名：张桂英｜关系：母亲｜性别：女｜年龄：72岁｜过敏史：磺胺类药物过敏｜既往病史：脑梗后遗症、左侧肢体活动受限｜行动能力：半失能，需一人协助｜照护备注：吞咽较慢，进食需坐起；每周两次康复训练' WHERE id IN (6, 8, 12, 17);

INSERT INTO order_item (id, order_id, item_type, item_id, name, subtitle, unit, cover_key, price, quantity, subtotal, duration, category_id, category_name) VALUES
(1001, 1, 'SERVICE', 1, '伤口换药与造口护理', '持证伤口造口专科护士上门，规范换药与居家护理指导', '次', 'wound', 168.00, 1, 168.00, 60, 1, '医疗护理'),
(1002, 1, 'PRODUCT', 6, '医用护理垫 60×90', '加厚锁水，整夜干爽', '包', 'pads', 59.00, 1, 59.00, NULL, 2, '护理耗材'),
(1003, 2, 'SERVICE', 11, '居家深度保洁', '不只擦表面，把厨房卫生间和卫生死角一起焕新', '次', 'cleaning', 399.00, 1, 399.00, 240, 5, '家政服务'),
(1004, 3, 'SERVICE', 9, '失能老人助浴照护', '两人协作、专业防滑，让洗澡这件小事更安心', '次', 'bath', 198.00, 1, 198.00, 90, 4, '养老照护'),
(1005, 4, 'SERVICE', 4, '慢病随访与用药指导', '把血压血糖管起来，让慢病管理更有章法', '次', 'followup', 128.00, 1, 128.00, 60, 1, '医疗护理'),
(1006, 5, 'SERVICE', 7, '产后修复与泌乳指导', '专业母婴护理师，陪你舒适度过产后恢复期', '次', 'postpartum', 268.00, 1, 268.00, 90, 3, '母婴护理'),
(1007, 6, 'SERVICE', 5, '术后居家康复训练', '康复治疗师一对一，循序渐进恢复关节与肌力', '次', 'rehab', 228.00, 1, 228.00, 60, 2, '康复理疗'),
(1008, 7, 'SERVICE', 10, '就医陪诊全程陪同', '从挂号取号到诊后记录，让就医不再手忙脚乱', '次', 'escort', 168.00, 1, 168.00, 240, 4, '养老照护'),
(1009, 8, 'SERVICE', 13, '空调深度清洗', '拆洗蒸发器与风轮，把藏在出风口的灰尘清掉', '台', 'appliance', 129.00, 1, 129.00, 60, 6, '家电清洗'),
(1010, 9, 'PRODUCT', 4, '上臂式电子血压计', '大屏语音播报，一键测量', '台', 'bpmonitor', 199.00, 1, 199.00, NULL, 3, '监测设备'),
(1011, 10, 'SERVICE', 12, '全屋收纳整理', '先理清生活动线，再决定每件物品的位置', '次', 'organize', 498.00, 1, 498.00, 300, 5, '家政服务'),
(1012, 11, 'SERVICE', 3, '留置胃管 / 尿管护理', '专科护士上门维护管路，减少来回奔波', '次', 'catheter', 188.00, 1, 188.00, 60, 1, '医疗护理'),
(1013, 12, 'PACKAGE', 3, '父母安心照护月卡', '陪诊、助浴、随访与健康监测，全月守护父母', '套', 'pkg_elder', 1680.00, 1, 1680.00, NULL, NULL, '康护套餐'),
(1014, 13, 'PACKAGE', 1, '术后安心康复包', '伤口换药 + 康复训练 + 居家随访，术后照护一步到位', '套', 'pkg_postop', 799.00, 1, 799.00, NULL, NULL, '康护套餐'),
(1015, 14, 'SERVICE', 6, '中风偏瘫肢体康复', '从床边训练到步态重建，帮助重拾生活自理', '次', 'mobility', 258.00, 1, 258.00, 60, 2, '康复理疗'),
(1016, 15, 'SERVICE', 13, '空调深度清洗', '拆洗蒸发器与风轮，把藏在出风口的灰尘清掉', '台', 'appliance', 129.00, 1, 129.00, 60, 6, '家电清洗'),
(1017, 16, 'PRODUCT', 1, '轻便折叠轮椅', '8.5kg 轻量车架，出行更从容', '辆', 'wheelchair', 699.00, 1, 699.00, NULL, 1, '康复辅具'),
(1018, 17, 'PRODUCT', 2, '多功能居家护理床', '手动升降，翻身与起背更省力', '张', 'nursingbed', 2680.00, 1, 2680.00, NULL, 1, '康复辅具'),
(1019, 18, 'PRODUCT', 9, '中老年高钙奶粉', '高钙高蛋白，补充日常营养', '罐', 'milk', 128.00, 2, 256.00, NULL, 4, '营养膳食'),
(1020, 19, 'SERVICE', 4, '慢病随访与用药指导', '把血压血糖管起来，让慢病管理更有章法', '次', 'followup', 128.00, 1, 128.00, 60, 1, '医疗护理'),
(1021, 20, 'PACKAGE', 2, '月子暖心照护包', '产后修复 + 月嫂到家 + 婴儿柔护用品', '套', 'pkg_maternity', 1980.00, 1, 1980.00, NULL, NULL, '康护套餐');

INSERT INTO order_log (id, order_id, action, title, detail, operator, created_at) VALUES
(1001, 1, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '林晓雨', DATEADD('DAY', -2, CURRENT_TIMESTAMP)),
(1002, 1, 'PAY', '支付成功', '微信支付已支付 ¥227.00，等待平台安排服务人员', '林晓雨', DATEADD('MINUTE', 5, DATEADD('DAY', -2, CURRENT_TIMESTAMP))),
(1003, 1, 'DISPATCH', '已为您安排服务人员', '服务人员：林芷若。服务开始前可继续沟通具体上门时间', '平台管理员', DATEADD('MINUTE', 12, DATEADD('DAY', -2, CURRENT_TIMESTAMP))),
(1004, 1, 'ACCEPT', '服务人员已接单', '林芷若已确认接单，将按约定时间上门', '林芷若', DATEADD('MINUTE', 25, DATEADD('DAY', -2, CURRENT_TIMESTAMP))),
(1005, 1, 'START', '服务已开始', '林芷若已到达服务地址并开始本次照护', '林芷若', DATEADD('HOUR', 9, DATEADD('DAY', -1, CURRENT_TIMESTAMP))),
(1006, 1, 'COMPLETE', '服务已完成', '已完成无菌换药与居家护理指导，并记录本次服务情况', '林芷若', DATEADD('HOUR', 11, DATEADD('DAY', -1, CURRENT_TIMESTAMP))),
(1007, 1, 'REVIEW', '已发表评价', '感谢您的真实反馈，我们已收到您的 5 星评价', '林晓雨', DATEADD('HOUR', 14, DATEADD('DAY', -1, CURRENT_TIMESTAMP))),
(1008, 2, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '林晓雨', DATEADD('HOUR', -3, CURRENT_TIMESTAMP)),
(1009, 2, 'PAY', '支付成功', '支付宝已支付 ¥399.00，等待平台安排服务人员', '林晓雨', DATEADD('HOUR', -2, CURRENT_TIMESTAMP)),
(1010, 2, 'DISPATCH', '已为您安排服务人员', '服务人员：苏小满。服务开始前可继续沟通具体上门时间', '平台管理员', DATEADD('MINUTE', -90, CURRENT_TIMESTAMP)),
(1011, 2, 'ACCEPT', '服务人员已接单', '苏小满已确认接单，将按约定时间上门', '苏小满', DATEADD('MINUTE', -80, CURRENT_TIMESTAMP)),
(1012, 2, 'START', '服务已开始', '苏小满已到达服务地址并开始全屋深度保洁', '苏小满', DATEADD('MINUTE', -40, CURRENT_TIMESTAMP)),
(1013, 3, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '林晓雨', DATEADD('HOUR', -5, CURRENT_TIMESTAMP)),
(1014, 3, 'PAY', '支付成功', '微信支付已支付 ¥198.00，等待平台安排服务人员', '林晓雨', DATEADD('HOUR', -4, CURRENT_TIMESTAMP)),
(1015, 3, 'DISPATCH', '已为您安排服务人员', '服务人员：王建国。服务开始前可继续沟通具体上门时间', '平台管理员', DATEADD('HOUR', -3, CURRENT_TIMESTAMP)),
(1016, 4, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '林晓雨', DATEADD('HOUR', -7, CURRENT_TIMESTAMP)),
(1017, 4, 'PAY', '支付成功', '支付宝已支付 ¥128.00，等待平台安排服务人员', '林晓雨', DATEADD('HOUR', -6, CURRENT_TIMESTAMP)),
(1018, 5, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '林晓雨', DATEADD('MINUTE', -30, CURRENT_TIMESTAMP)),
(1019, 6, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '张伟', DATEADD('DAY', -3, CURRENT_TIMESTAMP)),
(1020, 6, 'PAY', '支付成功', '微信支付已支付 ¥228.00，等待平台安排服务人员', '张伟', DATEADD('MINUTE', 8, DATEADD('DAY', -3, CURRENT_TIMESTAMP))),
(1021, 6, 'COMPLETE', '服务已完成', '完成居家康复训练与家庭训练计划指导', '周明远', DATEADD('HOUR', 10, DATEADD('DAY', -2, CURRENT_TIMESTAMP))),
(1022, 6, 'REVIEW', '已发表评价', '感谢您的真实反馈，我们已收到您的 5 星评价', '张伟', DATEADD('HOUR', 16, DATEADD('DAY', -2, CURRENT_TIMESTAMP))),
(1023, 7, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '刘芳', DATEADD('DAY', -2, CURRENT_TIMESTAMP)),
(1024, 7, 'PAY', '支付成功', '支付宝已支付 ¥168.00，等待平台安排服务人员', '刘芳', DATEADD('HOUR', 1, DATEADD('DAY', -2, CURRENT_TIMESTAMP))),
(1025, 7, 'COMPLETE', '服务已完成', '已陪同完成就诊，并回传医嘱记录', '王建国', DATEADD('HOUR', 15, DATEADD('DAY', -1, CURRENT_TIMESTAMP))),
(1026, 7, 'REVIEW', '已发表评价', '感谢您的真实反馈，我们已收到您的 5 星评价', '刘芳', DATEADD('HOUR', 18, DATEADD('DAY', -1, CURRENT_TIMESTAMP))),
(1027, 8, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '张伟', DATEADD('DAY', -2, CURRENT_TIMESTAMP)),
(1028, 8, 'PAY', '支付成功', '微信支付已支付 ¥129.00，等待平台安排服务人员', '张伟', DATEADD('DAY', -1, CURRENT_TIMESTAMP)),
(1029, 8, 'DISPATCH', '已为您安排服务人员', '服务人员：苏小满。服务开始前可继续沟通具体上门时间', '平台管理员', DATEADD('MINUTE', -100, CURRENT_TIMESTAMP)),
(1030, 8, 'REFUND_REQUEST', '已申请退款', '退款原因：家人临时安排了其他时间，希望改期或退款，平台将在 1 个工作日内处理', '张伟', DATEADD('HOUR', -1, CURRENT_TIMESTAMP)),
(1031, 9, 'CREATE', '订单已提交', '已为您锁定商品库存，请尽快完成支付', '刘芳', DATEADD('DAY', -4, CURRENT_TIMESTAMP)),
(1032, 9, 'PAY', '支付成功', '支付宝已支付 ¥199.00，等待平台安排发货', '刘芳', DATEADD('MINUTE', 4, DATEADD('DAY', -4, CURRENT_TIMESTAMP))),
(1033, 9, 'REFUND_APPROVE', '退款审核通过', '已同意退款，商品未发出，退款金额 ¥199.00', '平台管理员', DATEADD('DAY', -3, CURRENT_TIMESTAMP)),
(1034, 10, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '陈宇', DATEADD('DAY', -5, CURRENT_TIMESTAMP)),
(1035, 10, 'CANCEL', '订单已取消', '行程变更，暂时不需要收纳服务', '陈宇', DATEADD('DAY', -4, CURRENT_TIMESTAMP)),
(1036, 11, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '林晓雨', DATEADD('DAY', -5, CURRENT_TIMESTAMP)),
(1037, 11, 'PAY', '支付成功', '微信支付已支付 ¥188.00，等待平台安排服务人员', '林晓雨', DATEADD('MINUTE', 6, DATEADD('DAY', -5, CURRENT_TIMESTAMP))),
(1038, 11, 'COMPLETE', '服务已完成', '完成留置管路维护与家属护理要点指导', '许安然', DATEADD('HOUR', 11, DATEADD('DAY', -4, CURRENT_TIMESTAMP))),
(1039, 11, 'REVIEW', '已发表评价', '感谢您的真实反馈，我们已收到您的 5 星评价', '林晓雨', DATEADD('HOUR', 17, DATEADD('DAY', -4, CURRENT_TIMESTAMP))),
(1040, 12, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '张伟', DATEADD('DAY', -6, CURRENT_TIMESTAMP)),
(1041, 12, 'PAY', '支付成功', '支付宝已支付 ¥1680.00，等待平台安排服务人员', '张伟', DATEADD('MINUTE', 7, DATEADD('DAY', -6, CURRENT_TIMESTAMP))),
(1042, 12, 'COMPLETE', '服务已完成', '父母安心照护月卡已全部履约完成', '王建国', DATEADD('HOUR', 14, DATEADD('DAY', -5, CURRENT_TIMESTAMP))),
(1043, 12, 'REVIEW', '已发表评价', '感谢您的真实反馈，我们已收到您的 5 星评价', '张伟', DATEADD('HOUR', 18, DATEADD('DAY', -5, CURRENT_TIMESTAMP))),
(1044, 13, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '刘芳', DATEADD('DAY', -6, CURRENT_TIMESTAMP)),
(1045, 13, 'PAY', '支付成功', '微信支付已支付 ¥799.00，等待平台安排服务人员', '刘芳', DATEADD('MINUTE', 9, DATEADD('DAY', -6, CURRENT_TIMESTAMP))),
(1046, 13, 'COMPLETE', '服务已完成', '术后安心康复包全部履约完成', '林芷若', DATEADD('HOUR', 14, DATEADD('DAY', -5, CURRENT_TIMESTAMP))),
(1047, 13, 'REVIEW', '已发表评价', '感谢您的真实反馈，我们已收到您的 5 星评价', '刘芳', DATEADD('HOUR', 19, DATEADD('DAY', -5, CURRENT_TIMESTAMP))),
(1048, 14, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '陈宇', DATEADD('DAY', -7, CURRENT_TIMESTAMP)),
(1049, 14, 'PAY', '支付成功', '支付宝已支付 ¥258.00，等待平台安排服务人员', '陈宇', DATEADD('MINUTE', 5, DATEADD('DAY', -7, CURRENT_TIMESTAMP))),
(1050, 14, 'COMPLETE', '服务已完成', '完成偏瘫肢体康复训练与居家防跌倒指导', '周明远', DATEADD('HOUR', 13, DATEADD('DAY', -6, CURRENT_TIMESTAMP))),
(1051, 14, 'REVIEW', '已发表评价', '感谢您的真实反馈，我们已收到您的 5 星评价', '陈宇', DATEADD('HOUR', 18, DATEADD('DAY', -6, CURRENT_TIMESTAMP))),
(1052, 15, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '林晓雨', DATEADD('DAY', -7, CURRENT_TIMESTAMP)),
(1053, 15, 'PAY', '支付成功', '微信支付已支付 ¥129.00，等待平台安排服务人员', '林晓雨', DATEADD('MINUTE', 6, DATEADD('DAY', -7, CURRENT_TIMESTAMP))),
(1054, 15, 'COMPLETE', '服务已完成', '完成空调深度清洗与运行测试', '苏小满', DATEADD('HOUR', 16, DATEADD('DAY', -6, CURRENT_TIMESTAMP))),
(1055, 15, 'REVIEW', '已发表评价', '感谢您的真实反馈，我们已收到您的 5 星评价', '林晓雨', DATEADD('HOUR', 20, DATEADD('DAY', -6, CURRENT_TIMESTAMP))),
(1056, 16, 'CREATE', '订单已提交', '已为您锁定商品库存，请尽快完成支付', '林晓雨', DATEADD('HOUR', -4, CURRENT_TIMESTAMP)),
(1057, 16, 'PAY', '支付成功', '支付宝已支付 ¥699.00，等待平台安排发货', '林晓雨', DATEADD('HOUR', -3, CURRENT_TIMESTAMP)),
(1058, 17, 'CREATE', '订单已提交', '已为您锁定商品库存，请尽快完成支付', '张伟', DATEADD('DAY', -2, CURRENT_TIMESTAMP)),
(1059, 17, 'PAY', '支付成功', '微信支付已支付 ¥2680.00，等待平台安排服务人员', '张伟', DATEADD('DAY', -1, CURRENT_TIMESTAMP)),
(1060, 17, 'DISPATCH', '已为您安排服务人员', '服务人员：王建国。服务开始前可继续沟通具体上门时间', '平台管理员', DATEADD('MINUTE', -100, CURRENT_TIMESTAMP)),
(1061, 18, 'CREATE', '订单已提交', '已为您锁定商品库存，请尽快完成支付', '刘芳', DATEADD('DAY', -2, CURRENT_TIMESTAMP)),
(1062, 18, 'PAY', '支付成功', '支付宝已支付 ¥256.00，等待平台安排发货', '刘芳', DATEADD('MINUTE', 5, DATEADD('DAY', -2, CURRENT_TIMESTAMP))),
(1063, 18, 'COMPLETE', '订单已完成', '商品已签收，感谢您的信任', '平台管理员', DATEADD('HOUR', 15, DATEADD('DAY', -1, CURRENT_TIMESTAMP))),
(1064, 19, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '陈宇', DATEADD('HOUR', -6, CURRENT_TIMESTAMP)),
(1065, 19, 'PAY', '支付成功', '支付宝已支付 ¥128.00，等待平台安排服务人员', '陈宇', DATEADD('HOUR', -5, CURRENT_TIMESTAMP)),
(1066, 19, 'START', '服务已开始', '许安然已到达服务地址并开始慢病随访', '许安然', DATEADD('HOUR', -3, CURRENT_TIMESTAMP)),
(1067, 19, 'COMPLETE', '服务已完成', '已测量血压并完成用药清单梳理', '许安然', DATEADD('HOUR', -1, CURRENT_TIMESTAMP)),
(1068, 20, 'CREATE', '订单已提交', '已为您保留服务档期，请尽快完成支付', '刘芳', DATEADD('MINUTE', -15, CURRENT_TIMESTAMP));

INSERT INTO review (id, order_id, user_id, user_name, item_type, item_id, item_name, rating, content, tags, reply, status, created_at, updated_at) VALUES
(1, 1, 2, '林晓雨', 'SERVICE', 1, '伤口换药与造口护理', 5, '林护士很细心，换药前把用物和步骤都讲清楚了，也教了我们怎么观察伤口。父亲说在家换药比来回跑医院轻松很多，下次还约。', '专业细致,耐心讲解,准时上门', '感谢您的信任，祝林叔叔早日康复！', 1, DATEADD('DAY', -1, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(2, 6, 9, '张伟', 'SERVICE', 5, '术后居家康复训练', 5, '周老师根据我妈的恢复情况调整了训练强度，动作示范很清楚，还留了一份家庭训练计划。坚持练了两周，走路稳了不少。', '康复专业,方案清晰,态度亲和', '谢谢您的认可，记得按计划循序训练，有任何不适随时联系我们。', 1, DATEADD('DAY', -2, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(3, 7, 10, '刘芳', 'SERVICE', 10, '就医陪诊全程陪同', 5, '第一次一个人带父亲看病，陪诊员提前到了，取号、检查、取药都安排得井井有条，还把医嘱整理好发给我，省心很多。', '流程熟悉,贴心负责,诊后记录', '能帮您减轻一点奔波，就是我们工作的意义。祝叔叔身体健康！', 1, DATEADD('DAY', -1, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(4, 11, 2, '林晓雨', 'SERVICE', 3, '留置胃管 / 尿管护理', 5, '许护士操作很轻柔，先核对了管路信息再开始，结束以后又交代了观察要点和紧急联系方式，我们家属心里踏实多了。', '操作规范,讲解清楚,让人安心', '感谢您的反馈，居家管路护理一定要按医嘱定期维护。', 1, DATEADD('DAY', -4, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(5, 12, 9, '张伟', 'PACKAGE', 3, '父母安心照护月卡', 5, '月卡里的陪诊和随访都很实用，顾问会提前提醒，不用自己记着每一项。母亲说助浴的两位老师很照顾她的感受。', '套餐实用,提醒及时,服务周到', '谢谢您把父母的照护交给我们，有任何需要可随时联系专属顾问。', 1, DATEADD('DAY', -5, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(6, 13, 10, '刘芳', 'PACKAGE', 1, '术后安心康复包', 5, '从换药到康复训练都有人跟进，不用自己一个个去约。康复师每次都会问恢复感受，再调整训练，很专业。', '全程跟进,专业可靠,省心', '祝您顺利康复，也感谢您对我们团队的信任。', 1, DATEADD('DAY', -5, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(7, 14, 11, '陈宇', 'SERVICE', 6, '中风偏瘫肢体康复', 5, '周老师很有耐心，除了训练还教了家属怎么在家辅助，浴室和床边也给了防跌倒建议。父亲现在愿意主动练习了。', '有耐心,训练专业,防跌倒指导', NULL, 1, DATEADD('DAY', -6, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(8, 15, 2, '林晓雨', 'SERVICE', 13, '空调深度清洗', 5, '师傅上门先铺了防护垫，拆洗出来好多黑水，洗完试机正常，出风味道清新了很多，全程也很注意不弄脏地板。', '清洗彻底,防护到位,准时', '感谢您的认可，换季前记得再预约一次滤网清洗哦。', 1, DATEADD('DAY', -6, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP);

INSERT INTO cart_item (id, user_id, item_type, item_id, quantity, created_at, updated_at) VALUES
(1, 2, 'SERVICE', 5, 1, DATEADD('HOUR', -8, CURRENT_TIMESTAMP), DATEADD('HOUR', -8, CURRENT_TIMESTAMP)),
(2, 2, 'PRODUCT', 6, 2, DATEADD('DAY', -1, CURRENT_TIMESTAMP), DATEADD('HOUR', -5, CURRENT_TIMESTAMP)),
(3, 2, 'PACKAGE', 1, 1, DATEADD('DAY', -1, CURRENT_TIMESTAMP), DATEADD('DAY', -1, CURRENT_TIMESTAMP));
