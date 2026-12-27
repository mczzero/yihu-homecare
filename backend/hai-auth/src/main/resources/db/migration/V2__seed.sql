INSERT INTO app_user (id, username, password, nickname, phone, role, status, created_at, updated_at) VALUES
(1, 'admin', '{noop}123456', '颐护管理员', '13800000000', 'ADMIN', 1, DATEADD('DAY', -90, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(2, 'customer', '{noop}123456', '林晓雨', '13800000001', 'CUSTOMER', 1, DATEADD('DAY', -60, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(3, 'nurse01', '{noop}123456', '林芷若', '13800000011', 'STAFF', 1, DATEADD('DAY', -60, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(4, 'rehab01', '{noop}123456', '周明远', '13800000012', 'STAFF', 1, DATEADD('DAY', -55, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(5, 'maternity01', '{noop}123456', '陈慧兰', '13800000013', 'STAFF', 1, DATEADD('DAY', -50, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(6, 'elder01', '{noop}123456', '王建国', '13800000014', 'STAFF', 1, DATEADD('DAY', -50, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(7, 'house01', '{noop}123456', '苏小满', '13800000015', 'STAFF', 1, DATEADD('DAY', -45, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(8, 'nurse02', '{noop}123456', '许安然', '13800000016', 'STAFF', 1, DATEADD('DAY', -40, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(9, 'zhangwei', '{noop}123456', '张伟', '13800000021', 'CUSTOMER', 1, DATEADD('DAY', -24, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(10, 'liufang', '{noop}123456', '刘芳', '13800000022', 'CUSTOMER', 1, DATEADD('DAY', -16, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(11, 'chenyu', '{noop}123456', '陈宇', '13800000023', 'CUSTOMER', 1, DATEADD('DAY', -8, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP);

INSERT INTO address (id, user_id, contact_name, contact_phone, region, detail, tag, is_default, created_at, updated_at) VALUES
(1, 2, '林晓雨', '13800000001', '湖北省 武汉市 洪山区', '珞南街道 街道口·春晓花园 3 栋 2 单元 1202 室', '家', 1, DATEADD('DAY', -30, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(2, 2, '林建国', '13800000002', '湖北省 武汉市 武昌区', '中南路街道 梅苑小区 6 栋 1 单元 302 室', '父母家', 0, DATEADD('DAY', -20, CURRENT_TIMESTAMP), DATEADD('DAY', -2, CURRENT_TIMESTAMP)),
(3, 9, '张伟', '13800000021', '湖北省 武汉市 江汉区', '常青街道 常青花园 5 区 12 栋 501 室', '家', 1, DATEADD('DAY', -10, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(4, 10, '刘芳', '13800000022', '湖北省 武汉市 汉阳区', '琴断口街道 金龙花园 2 栋 1803 室', '家', 1, DATEADD('DAY', -8, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP);

INSERT INTO family_member (id, user_id, name, relation, gender, age, phone, allergies, medical_history, mobility, care_notes, created_at, updated_at) VALUES
(1, 2, '林晓雨', '本人', '女', 31, '13800000001', '无已知过敏史', '暂无', '行动自如', '产后第 42 天，需进行产后修复评估', DATEADD('DAY', -25, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(2, 2, '林建国', '父亲', '男', 68, '13800000002', '青霉素过敏', '高血压 10 年、2 型糖尿病、右膝关节置换术后 3 周', '需助行器短距离行走', '夜间起夜需陪同；低盐低糖饮食；伤口敷料保持干燥', DATEADD('DAY', -22, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(3, 2, '周秀兰', '母亲', '女', 65, '13800000003', '无已知过敏史', '高脂血症、轻度骨质疏松', '行动自如', '洗澡时需防滑，浴室已加装扶手', DATEADD('DAY', -18, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP),
(4, 9, '张桂英', '母亲', '女', 72, '13800000024', '磺胺类药物过敏', '脑梗后遗症、左侧肢体活动受限', '半失能，需一人协助', '吞咽较慢，进食需坐起；每周两次康复训练', DATEADD('DAY', -12, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP);

INSERT INTO favorite (id, user_id, target_type, target_id, created_at) VALUES
(1, 2, 'SERVICE', 1, DATEADD('DAY', -5, CURRENT_TIMESTAMP)),
(2, 2, 'PRODUCT', 1, DATEADD('DAY', -4, CURRENT_TIMESTAMP)),
(3, 2, 'PACKAGE', 1, DATEADD('DAY', -3, CURRENT_TIMESTAMP));
