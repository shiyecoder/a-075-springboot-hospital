-- ============================================================
-- 医院信息管理系统 数据库脚本
-- 数据库: hospital_db
-- ============================================================

DROP DATABASE IF EXISTS hospital_db;
CREATE DATABASE hospital_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE hospital_db;

-- ============================================================
-- 1. 系统角色表
-- ============================================================
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '角色名称',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(200) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='系统角色表';

-- ============================================================
-- 2. 科室表
-- ============================================================
CREATE TABLE department (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '科室名称',
    code VARCHAR(50) COMMENT '科室编码',
    leader VARCHAR(50) COMMENT '负责人',
    phone VARCHAR(20) COMMENT '联系电话',
    description VARCHAR(500) COMMENT '科室描述',
    status TINYINT DEFAULT 1 COMMENT '0-停诊 1-正常',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='科室表';

-- ============================================================
-- 3. 系统用户表
-- ============================================================
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(MD5)',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    avatar VARCHAR(255) COMMENT '头像路径',
    gender TINYINT DEFAULT 0 COMMENT '0-男 1-女',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    department_id BIGINT COMMENT '所属科室',
    role_id BIGINT COMMENT '角色ID',
    status TINYINT DEFAULT 1 COMMENT '0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES department(id) ON DELETE SET NULL,
    FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE SET NULL
) COMMENT='系统用户表';

-- ============================================================
-- 4. 系统菜单表
-- ============================================================
CREATE TABLE sys_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    icon VARCHAR(100) COMMENT '图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    type TINYINT COMMENT '0-目录 1-菜单 2-按钮',
    permission VARCHAR(100) COMMENT '权限标识',
    status TINYINT DEFAULT 1 COMMENT '0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='系统菜单表';

-- ============================================================
-- 5. 角色菜单关联表
-- ============================================================
CREATE TABLE sys_role_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE,
    FOREIGN KEY (menu_id) REFERENCES sys_menu(id) ON DELETE CASCADE
) COMMENT='角色菜单关联表';

-- ============================================================
-- 6. 系统操作日志表
-- ============================================================
CREATE TABLE sys_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '操作用户名',
    operation VARCHAR(200) COMMENT '操作描述',
    method VARCHAR(200) COMMENT '请求方法',
    params TEXT COMMENT '请求参数',
    ip VARCHAR(50) COMMENT 'IP地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='系统操作日志表';

-- ============================================================
-- 7. 患者表
-- ============================================================
CREATE TABLE patient (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender TINYINT DEFAULT 0 COMMENT '0-男 1-女',
    age INT COMMENT '年龄',
    birth_date DATE COMMENT '出生日期',
    id_card VARCHAR(20) COMMENT '身份证号',
    phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(200) COMMENT '家庭住址',
    avatar VARCHAR(255) COMMENT '头像',
    medical_history TEXT COMMENT '既往病史',
    allergy_history VARCHAR(500) COMMENT '过敏史',
    emergency_contact VARCHAR(50) COMMENT '紧急联系人',
    emergency_phone VARCHAR(20) COMMENT '紧急联系电话',
    status TINYINT DEFAULT 1 COMMENT '0-已注销 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='患者表';

-- ============================================================
-- 8. 挂号表
-- ============================================================
CREATE TABLE registration (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reg_no VARCHAR(50) NOT NULL UNIQUE COMMENT '挂号编号',
    patient_id BIGINT NOT NULL COMMENT '患者ID',
    patient_name VARCHAR(50) COMMENT '患者姓名',
    department_id BIGINT NOT NULL COMMENT '就诊科室',
    department_name VARCHAR(100) COMMENT '科室名称',
    doctor_id BIGINT NOT NULL COMMENT '接诊医生',
    doctor_name VARCHAR(50) COMMENT '医生姓名',
    reg_type TINYINT DEFAULT 1 COMMENT '挂号类型：1-普通 2-专家',
    reg_time DATETIME COMMENT '挂号时间',
    fee DECIMAL(10,2) DEFAULT 0 COMMENT '挂号费',
    status TINYINT DEFAULT 0 COMMENT '0-待就诊 1-就诊中 2-已完成 3-已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='挂号表';

-- ============================================================
-- 9. 病历表
-- ============================================================
CREATE TABLE medical_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    record_no VARCHAR(50) NOT NULL UNIQUE COMMENT '病历编号',
    patient_id BIGINT NOT NULL COMMENT '患者ID',
    patient_name VARCHAR(50) COMMENT '患者姓名',
    doctor_id BIGINT NOT NULL COMMENT '医生ID',
    doctor_name VARCHAR(50) COMMENT '医生姓名',
    registration_id BIGINT COMMENT '关联挂号ID',
    department_name VARCHAR(100) COMMENT '就诊科室',
    chief_complaint TEXT COMMENT '主诉',
    present_illness TEXT COMMENT '现病史',
    diagnosis VARCHAR(500) COMMENT '诊断结果',
    treatment TEXT COMMENT '治疗方案',
    remark TEXT COMMENT '备注',
    visit_time DATETIME COMMENT '就诊时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='病历表';

-- ============================================================
-- 10. 处方表
-- ============================================================
CREATE TABLE prescription (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    prescription_no VARCHAR(50) NOT NULL UNIQUE COMMENT '处方编号',
    patient_id BIGINT NOT NULL COMMENT '患者ID',
    patient_name VARCHAR(50) COMMENT '患者姓名',
    doctor_id BIGINT NOT NULL COMMENT '医生ID',
    doctor_name VARCHAR(50) COMMENT '医生姓名',
    medical_record_id BIGINT COMMENT '关联病历ID',
    diagnosis VARCHAR(500) COMMENT '诊断结果',
    total_amount DECIMAL(10,2) DEFAULT 0 COMMENT '总金额',
    status TINYINT DEFAULT 0 COMMENT '0-待发药 1-已发药 2-已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='处方表';

-- ============================================================
-- 11. 处方明细表
-- ============================================================
CREATE TABLE prescription_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    prescription_id BIGINT NOT NULL COMMENT '处方ID',
    drug_id BIGINT NOT NULL COMMENT '药品ID',
    drug_name VARCHAR(100) COMMENT '药品名称',
    specification VARCHAR(100) COMMENT '规格',
    quantity INT NOT NULL COMMENT '数量',
    dosage VARCHAR(100) COMMENT '用法用量',
    frequency VARCHAR(100) COMMENT '使用频率',
    unit_price DECIMAL(10,2) COMMENT '单价',
    amount DECIMAL(10,2) COMMENT '金额',
    FOREIGN KEY (prescription_id) REFERENCES prescription(id) ON DELETE CASCADE
) COMMENT='处方明细表';

-- ============================================================
-- 12. 药品表
-- ============================================================
CREATE TABLE drug (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '药品名称',
    code VARCHAR(50) COMMENT '药品编码',
    category VARCHAR(50) COMMENT '药品分类',
    specification VARCHAR(100) COMMENT '规格',
    unit VARCHAR(20) COMMENT '单位',
    manufacturer VARCHAR(200) COMMENT '生产厂家',
    purchase_price DECIMAL(10,2) COMMENT '采购价',
    selling_price DECIMAL(10,2) COMMENT '售价',
    stock INT DEFAULT 0 COMMENT '库存量',
    warning_stock INT DEFAULT 10 COMMENT '预警库存',
    image VARCHAR(255) COMMENT '药品图片',
    description TEXT COMMENT '药品说明',
    status TINYINT DEFAULT 1 COMMENT '0-停用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='药品表';

-- ============================================================
-- 13. 药品入库表
-- ============================================================
CREATE TABLE drug_inbound (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    inbound_no VARCHAR(50) NOT NULL UNIQUE COMMENT '入库单号',
    drug_id BIGINT NOT NULL COMMENT '药品ID',
    drug_name VARCHAR(100) COMMENT '药品名称',
    quantity INT NOT NULL COMMENT '入库数量',
    unit_price DECIMAL(10,2) COMMENT '入库单价',
    total_amount DECIMAL(10,2) COMMENT '入库总额',
    supplier VARCHAR(200) COMMENT '供应商',
    batch_no VARCHAR(50) COMMENT '批次号',
    production_date DATE COMMENT '生产日期',
    expiry_date DATE COMMENT '有效期至',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='药品入库表';

-- ============================================================
-- 14. 药品出库表
-- ============================================================
CREATE TABLE drug_outbound (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    outbound_no VARCHAR(50) NOT NULL UNIQUE COMMENT '出库单号',
    drug_id BIGINT NOT NULL COMMENT '药品ID',
    drug_name VARCHAR(100) COMMENT '药品名称',
    quantity INT NOT NULL COMMENT '出库数量',
    prescription_id BIGINT COMMENT '关联处方ID',
    patient_name VARCHAR(50) COMMENT '患者姓名',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='药品出库表';

-- ============================================================
-- 15. 收费账单表
-- ============================================================
CREATE TABLE billing (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    bill_no VARCHAR(50) NOT NULL UNIQUE COMMENT '账单编号',
    patient_id BIGINT NOT NULL COMMENT '患者ID',
    patient_name VARCHAR(50) COMMENT '患者姓名',
    total_amount DECIMAL(10,2) DEFAULT 0 COMMENT '总金额',
    paid_amount DECIMAL(10,2) DEFAULT 0 COMMENT '已付金额',
    pay_type TINYINT COMMENT '0-现金 1-医保 2-银行卡 3-微信 4-支付宝',
    pay_time DATETIME COMMENT '支付时间',
    status TINYINT DEFAULT 0 COMMENT '0-待支付 1-已支付 2-已退费',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='收费账单表';

-- ============================================================
-- 16. 账单明细表
-- ============================================================
CREATE TABLE billing_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    billing_id BIGINT NOT NULL COMMENT '账单ID',
    item_name VARCHAR(100) COMMENT '收费项目名称',
    item_type VARCHAR(50) COMMENT '项目类型: 挂号费/检查费/药品费/治疗费',
    quantity INT DEFAULT 1 COMMENT '数量',
    unit_price DECIMAL(10,2) COMMENT '单价',
    amount DECIMAL(10,2) COMMENT '金额',
    FOREIGN KEY (billing_id) REFERENCES billing(id) ON DELETE CASCADE
) COMMENT='账单明细表';

-- ============================================================
-- 17. 公告通知表
-- ============================================================
CREATE TABLE notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    type TINYINT DEFAULT 0 COMMENT '0-通知 1-公告',
    publisher_id BIGINT COMMENT '发布人ID',
    publisher_name VARCHAR(50) COMMENT '发布人',
    status TINYINT DEFAULT 1 COMMENT '0-草稿 1-已发布',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='公告通知表';


-- ============================================================
-- ====================== 初始数据 ============================
-- ============================================================

-- 角色数据
INSERT INTO sys_role (id, name, code, description) VALUES
(1, '系统管理员', 'ADMIN', '拥有系统全部权限'),
(2, '医生', 'DOCTOR', '门诊接诊、病历管理、处方开具'),
(3, '护士', 'NURSE', '患者管理、医嘱执行辅助'),
(4, '药房人员', 'PHARMACIST', '药品管理、出入库管理'),
(5, '财务人员', 'FINANCE', '收费管理、财务报表');

-- 科室数据
INSERT INTO department (id, name, code, leader, phone, description, sort_order) VALUES
(1, '内科', 'NK', '张建国', '0370-8001001', '负责内脏疾病的诊断和治疗', 1),
(2, '外科', 'WK', '李国强', '0370-8001002', '负责手术治疗及围手术期管理', 2),
(3, '儿科', 'EK', '王丽华', '0370-8001003', '负责14岁以下儿童疾病的诊治', 3),
(4, '妇产科', 'FCK', '赵秀英', '0370-8001004', '负责妇科疾病及产科诊疗', 4),
(5, '骨科', 'GK', '刘志远', '0370-8001005', '负责骨骼、关节及肌肉疾病诊治', 5),
(6, '眼科', 'YK', '陈明辉', '0370-8001006', '负责眼部疾病的诊断和治疗', 6),
(7, '口腔科', 'KQK', '孙海燕', '0370-8001007', '负责口腔及牙齿疾病的诊治', 7),
(8, '皮肤科', 'PFK', '周文静', '0370-8001008', '负责皮肤及皮下组织疾病诊治', 8),
(9, '急诊科', 'JZK', '吴大伟', '0370-8001009', '负责急危重症患者的紧急救治', 9),
(10, '中医科', 'ZYK', '马国良', '0370-8001010', '运用中医理论进行疾病诊疗', 10);

-- 系统用户数据 (密码均为MD5加密的 123456 => e10adc3949ba59abbe56e057f20f883e)
INSERT INTO sys_user (id, username, password, name, gender, phone, email, department_id, role_id) VALUES
(1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '超级管理员', 0, '13800000001', 'admin@hospital.com', NULL, 1),
(2, 'zhangjianguo', 'e10adc3949ba59abbe56e057f20f883e', '张建国', 0, '13800000002', 'zjg@hospital.com', 1, 2),
(3, 'liguoqiang', 'e10adc3949ba59abbe56e057f20f883e', '李国强', 0, '13800000003', 'lgq@hospital.com', 2, 2),
(4, 'wanglihua', 'e10adc3949ba59abbe56e057f20f883e', '王丽华', 1, '13800000004', 'wlh@hospital.com', 3, 2),
(5, 'zhaoxiuying', 'e10adc3949ba59abbe56e057f20f883e', '赵秀英', 1, '13800000005', 'zxy@hospital.com', 4, 2),
(6, 'liuzhiyuan', 'e10adc3949ba59abbe56e057f20f883e', '刘志远', 0, '13800000006', 'lzy@hospital.com', 5, 2),
(7, 'chenminghui', 'e10adc3949ba59abbe56e057f20f883e', '陈明辉', 0, '13800000007', 'cmh@hospital.com', 6, 2),
(8, 'sunhaiyan', 'e10adc3949ba59abbe56e057f20f883e', '孙海燕', 1, '13800000008', 'shy@hospital.com', 7, 2),
(9, 'nurse_li', 'e10adc3949ba59abbe56e057f20f883e', '李小护', 1, '13800000009', 'lxh@hospital.com', 1, 3),
(10, 'nurse_wang', 'e10adc3949ba59abbe56e057f20f883e', '王小护', 1, '13800000010', 'wxh@hospital.com', 2, 3),
(11, 'nurse_zhao', 'e10adc3949ba59abbe56e057f20f883e', '赵小护', 1, '13800000011', 'zxh@hospital.com', 3, 3),
(12, 'pharm_liu', 'e10adc3949ba59abbe56e057f20f883e', '刘药师', 0, '13800000012', 'lys@hospital.com', NULL, 4),
(13, 'pharm_chen', 'e10adc3949ba59abbe56e057f20f883e', '陈药师', 1, '13800000013', 'cys@hospital.com', NULL, 4),
(14, 'fin_zhang', 'e10adc3949ba59abbe56e057f20f883e', '张财务', 1, '13800000014', 'zcw@hospital.com', NULL, 5),
(15, 'fin_wang', 'e10adc3949ba59abbe56e057f20f883e', '王财务', 0, '13800000015', 'wcw@hospital.com', NULL, 5);

-- 系统菜单数据
INSERT INTO sys_menu (id, parent_id, name, path, component, icon, sort_order, type) VALUES
(1, 0, '首页', '/dashboard', 'dashboard/index', 'Odometer', 1, 1),
(2, 0, '患者管理', '/patient', '', 'User', 2, 0),
(21, 2, '患者列表', '/patient/list', 'patient/index', 'List', 1, 1),
(22, 2, '患者病历', '/patient/record', 'patient/record', 'Document', 2, 1),
(3, 0, '门诊管理', '/outpatient', '', 'FirstAidKit', 3, 0),
(31, 3, '挂号管理', '/outpatient/registration', 'outpatient/registration', 'Tickets', 1, 1),
(32, 3, '接诊记录', '/outpatient/consultation', 'outpatient/consultation', 'Notebook', 2, 1),
(33, 3, '处方管理', '/outpatient/prescription', 'outpatient/prescription', 'Reading', 3, 1),
(4, 0, '药房管理', '/pharmacy', '', 'TakeawayBox', 4, 0),
(41, 4, '药品管理', '/pharmacy/drug', 'pharmacy/drug', 'Coin', 1, 1),
(42, 4, '入库管理', '/pharmacy/inbound', 'pharmacy/inbound', 'Download', 2, 1),
(43, 4, '出库管理', '/pharmacy/outbound', 'pharmacy/outbound', 'Upload', 3, 1),
(5, 0, '财务管理', '/finance', '', 'Money', 5, 0),
(51, 5, '收费管理', '/finance/billing', 'finance/billing', 'CreditCard', 1, 1),
(52, 5, '财务报表', '/finance/report', 'finance/report', 'DataAnalysis', 2, 1),
(6, 0, '系统管理', '/system', '', 'Setting', 6, 0),
(61, 6, '用户管理', '/system/user', 'system/user', 'UserFilled', 1, 1),
(62, 6, '角色管理', '/system/role', 'system/role', 'Avatar', 2, 1),
(63, 6, '科室管理', '/system/department', 'system/department', 'OfficeBuilding', 3, 1),
(64, 6, '菜单管理', '/system/menu', 'system/menu', 'Menu', 4, 1),
(65, 6, '公告管理', '/system/notice', 'system/notice', 'Bell', 5, 1),
(66, 6, '操作日志', '/system/log', 'system/log', 'Memo', 6, 1);

-- 角色菜单关联（管理员拥有全部菜单）
-- 医生：不包含"挂号管理"（挂号由护士负责），保留病历、处方
-- 护士：负责"挂号管理"
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1,1),(1,2),(1,21),(1,22),(1,3),(1,31),(1,32),(1,33),(1,4),(1,41),(1,42),(1,43),(1,5),(1,51),(1,52),(1,6),(1,61),(1,62),(1,63),(1,64),(1,65),(1,66),
(2,1),(2,2),(2,21),(2,22),(2,3),(2,32),(2,33),
(3,1),(3,2),(3,21),(3,22),(3,3),(3,31),
(4,1),(4,4),(4,41),(4,42),(4,43),
(5,1),(5,5),(5,51),(5,52);

-- 患者数据
INSERT INTO patient (id, name, gender, age, birth_date, id_card, phone, address, medical_history, allergy_history, emergency_contact, emergency_phone) VALUES
(1, '张三', 0, 35, '1991-03-15', '411402199103150011', '15900000001', '商丘市睢阳区中山路100号', '无', '青霉素过敏', '张大明', '15900000101'),
(2, '李四', 0, 42, '1984-07-22', '411402198407220022', '15900000002', '商丘市梁园区民主路88号', '高血压病史3年', '无', '李明', '15900000102'),
(3, '王芳', 1, 28, '1998-01-10', '411402199801100033', '15900000003', '商丘市睢阳区神火大道66号', '无', '磺胺类药物过敏', '王强', '15900000103'),
(4, '赵刚', 0, 55, '1971-11-05', '411402197111050044', '15900000004', '商丘市梁园区归德路200号', '糖尿病10年，冠心病5年', '无', '赵丽', '15900000104'),
(5, '孙小美', 1, 8, '2018-05-20', '411402201805200055', '15900000005', '商丘市睢阳区南京路45号', '无', '无', '孙伟', '15900000105'),
(6, '周磊', 0, 60, '1966-02-14', '411402196602140066', '15900000006', '商丘市梁园区凯旋路120号', '脑梗死后遗症', '头孢类过敏', '周云', '15900000106'),
(7, '吴静', 1, 32, '1994-09-03', '411402199409030077', '15900000007', '商丘市睢阳区华夏路78号', '无', '无', '吴刚', '15900000107'),
(8, '郑浩', 0, 45, '1981-04-18', '411402198104180088', '15900000008', '商丘市梁园区团结路56号', '腰椎间盘突出', '无', '郑丽', '15900000108'),
(9, '钱多多', 0, 22, '2004-08-08', '411402200408080099', '15900000009', '商丘市睢阳区长江路90号', '无', '花粉过敏', '钱伟', '15900000109'),
(10, '刘敏', 1, 38, '1988-12-25', '411402198812250110', '15900000010', '商丘市梁园区珠江路33号', '甲状腺功能减退', '碘过敏', '刘大成', '15900000110'),
(11, '陈晨', 0, 50, '1976-06-30', '411402197606300121', '15900000011', '商丘市睢阳区黄河路15号', '高血脂、脂肪肝', '无', '陈兰', '15900000111'),
(12, '杨洋', 1, 26, '2000-03-12', '411402200003120132', '15900000012', '商丘市梁园区长征路77号', '无', '无', '杨明', '15900000112'),
(13, '黄建华', 0, 68, '1958-10-01', '411402195810010143', '15900000013', '商丘市睢阳区解放路188号', '慢性支气管炎15年，肺气肿', '链霉素过敏', '黄丽', '15900000113'),
(14, '许文静', 1, 30, '1996-07-15', '411402199607150154', '15900000014', '商丘市梁园区胜利路22号', '无', '无', '许强', '15900000114'),
(15, '何军', 0, 47, '1979-01-28', '411402197901280165', '15900000015', '商丘市睢阳区建设路99号', '痛风病史5年', '无', '何芳', '15900000115');

-- 挂号数据
INSERT INTO registration (id, reg_no, patient_id, patient_name, department_id, department_name, doctor_id, doctor_name, reg_time, fee, status) VALUES
(1, 'REG20260201001', 1, '张三', 1, '内科', 2, '张建国', '2026-02-01 08:30:00', 15.00, 2),
(2, 'REG20260201002', 2, '李四', 1, '内科', 2, '张建国', '2026-02-01 09:00:00', 15.00, 2),
(3, 'REG20260201003', 3, '王芳', 4, '妇产科', 5, '赵秀英', '2026-02-01 09:30:00', 20.00, 2),
(4, 'REG20260201004', 4, '赵刚', 1, '内科', 2, '张建国', '2026-02-01 10:00:00', 15.00, 2),
(5, 'REG20260202001', 5, '孙小美', 3, '儿科', 4, '王丽华', '2026-02-02 08:00:00', 15.00, 2),
(6, 'REG20260202002', 6, '周磊', 1, '内科', 2, '张建国', '2026-02-02 08:30:00', 15.00, 2),
(7, 'REG20260202003', 7, '吴静', 8, '皮肤科', 8, '孙海燕', '2026-02-02 09:00:00', 10.00, 2),
(8, 'REG20260203001', 8, '郑浩', 5, '骨科', 6, '刘志远', '2026-02-03 08:30:00', 20.00, 2),
(9, 'REG20260203002', 9, '钱多多', 6, '眼科', 7, '陈明辉', '2026-02-03 09:00:00', 15.00, 1),
(10, 'REG20260203003', 10, '刘敏', 1, '内科', 2, '张建国', '2026-02-03 10:00:00', 15.00, 2),
(11, 'REG20260204001', 11, '陈晨', 1, '内科', 2, '张建国', '2026-02-04 08:00:00', 15.00, 2),
(12, 'REG20260204002', 12, '杨洋', 7, '口腔科', 8, '孙海燕', '2026-02-04 09:00:00', 25.00, 0),
(13, 'REG20260205001', 13, '黄建华', 1, '内科', 2, '张建国', '2026-02-05 08:30:00', 15.00, 2),
(14, 'REG20260205002', 14, '许文静', 4, '妇产科', 5, '赵秀英', '2026-02-05 09:00:00', 20.00, 0),
(15, 'REG20260205003', 15, '何军', 10, '中医科', 2, '张建国', '2026-02-05 10:00:00', 20.00, 0);

-- 病历数据
INSERT INTO medical_record (id, record_no, patient_id, patient_name, doctor_id, doctor_name, registration_id, department_name, chief_complaint, present_illness, diagnosis, treatment) VALUES
(1, 'MR20260201001', 1, '张三', 2, '张建国', 1, '内科', '咳嗽、发热3天', '患者3天前受凉后出现咳嗽，伴发热，体温最高38.5°C，有少量白痰', '急性上呼吸道感染', '口服头孢克洛胶囊，每次0.25g，每日3次；布洛芬退热'),
(2, 'MR20260201002', 2, '李四', 2, '张建国', 2, '内科', '头晕、头痛2天', '患者2天前无明显诱因出现头晕、头痛，测量血压165/100mmHg', '高血压病2级', '口服氨氯地平片5mg，每日1次；注意饮食清淡，定期监测血压'),
(3, 'MR20260201003', 3, '王芳', 5, '赵秀英', 3, '妇产科', '下腹痛1周', '患者1周前出现下腹坠胀痛，伴月经不规律', '慢性盆腔炎', '口服妇科千金片，配合物理治疗'),
(4, 'MR20260201004', 4, '赵刚', 2, '张建国', 4, '内科', '口渴多饮、多尿加重1个月', '糖尿病患者，近1月血糖控制不佳，空腹血糖12.5mmol/L', '2型糖尿病（血糖控制不佳）', '调整胰岛素用量，增加二甲双胍500mg，每日2次'),
(5, 'MR20260202001', 5, '孙小美', 4, '王丽华', 5, '儿科', '流涕、咳嗽2天', '患儿2天前出现流清涕、偶有咳嗽，无发热', '小儿急性上呼吸道感染', '口服小儿氨酚黄那敏颗粒，注意休息及饮水'),
(6, 'MR20260202002', 6, '周磊', 2, '张建国', 6, '内科', '言语不清加重3天', '脑梗死后遗症患者，近3日言语含糊加重', '脑梗死后遗症', '继续口服阿司匹林、阿托伐他汀，加用脑蛋白水解物注射液'),
(7, 'MR20260202003', 7, '吴静', 8, '孙海燕', 7, '皮肤科', '面部红疹伴瘙痒1周', '1周前面部出现散在红色丘疹，伴明显瘙痒', '过敏性皮炎', '外用糠酸莫米松乳膏，口服氯雷他定片'),
(8, 'MR20260203001', 8, '郑浩', 6, '刘志远', 8, '骨科', '腰痛伴左下肢放射痛2周', '患者2周前搬重物后出现腰痛，伴左下肢后外侧放射痛', '腰椎间盘突出症（L4/5）', '牵引治疗，口服塞来昔布胶囊，注意卧床休息'),
(9, 'MR20260203002', 10, '刘敏', 2, '张建国', 10, '内科', '乏力、畏寒2个月', '患者2个月来感觉乏力、畏寒，体重增加约3kg', '甲状腺功能减退', '口服左甲状腺素钠片50μg，每日1次，4周后复查甲功'),
(10, 'MR20260204001', 11, '陈晨', 2, '张建国', 11, '内科', '体检发现血脂异常', '体检：总胆固醇7.2mmol/L，甘油三酯3.8mmol/L，B超示脂肪肝', '高脂血症、脂肪肝', '口服阿托伐他汀钙片20mg，每晚1次，控制饮食，加强运动'),
(11, 'MR20260205001', 13, '黄建华', 2, '张建国', 13, '内科', '咳嗽、咳痰加重1周', '慢性支气管炎患者，1周来咳嗽加重，痰量增多，色黄稠', '慢性支气管炎急性发作', '口服阿莫西林胶囊，异丙托溴铵雾化吸入，化痰止咳');

-- 药品数据
INSERT INTO drug (id, name, code, category, specification, unit, manufacturer, purchase_price, selling_price, stock, warning_stock, description) VALUES
(1, '阿莫西林胶囊', 'D001', '抗生素', '0.25g*24粒', '盒', '华北制药股份有限公司', 3.50, 8.50, 500, 50, '适用于敏感菌所致的各种感染'),
(2, '布洛芬缓释胶囊', 'D002', '解热镇痛', '0.3g*20粒', '盒', '中美天津史克制药有限公司', 5.00, 12.80, 300, 30, '用于减轻中度疼痛及退热'),
(3, '氨氯地平片', 'D003', '降压药', '5mg*14片', '盒', '辉瑞制药有限公司', 8.00, 22.50, 200, 20, '用于高血压和心绞痛'),
(4, '二甲双胍片', 'D004', '降糖药', '0.5g*20片', '盒', '中美上海施贵宝制药有限公司', 4.00, 11.00, 250, 30, '用于2型糖尿病'),
(5, '头孢克洛胶囊', 'D005', '抗生素', '0.25g*12粒', '盒', '礼来苏州制药有限公司', 6.00, 15.00, 350, 30, '适用于呼吸道、泌尿道等感染'),
(6, '阿司匹林肠溶片', 'D006', '抗血小板', '100mg*30片', '盒', '拜耳医药保健有限公司', 5.50, 16.00, 400, 40, '用于血栓预防'),
(7, '阿托伐他汀钙片', 'D007', '降脂药', '20mg*7片', '盒', '辉瑞制药有限公司', 12.00, 35.00, 180, 20, '用于高脂血症和冠心病'),
(8, '氯雷他定片', 'D008', '抗过敏', '10mg*6片', '盒', '上海先灵葆雅制药有限公司', 3.00, 9.80, 280, 30, '用于过敏性鼻炎、荨麻疹等'),
(9, '奥美拉唑肠溶胶囊', 'D009', '胃药', '20mg*14粒', '盒', '阿斯利康制药有限公司', 7.00, 18.50, 220, 25, '用于胃溃疡、反流性食管炎'),
(10, '左甲状腺素钠片', 'D010', '甲状腺药', '50μg*100片', '盒', '德国默克公司', 15.00, 38.00, 120, 15, '用于甲状腺功能减退'),
(11, '塞来昔布胶囊', 'D011', '消炎镇痛', '200mg*6粒', '盒', '辉瑞制药有限公司', 10.00, 28.00, 150, 15, '用于骨关节炎和类风湿性关节炎'),
(12, '小儿氨酚黄那敏颗粒', 'D012', '儿科用药', '6g*10袋', '盒', '华润三九医药股份有限公司', 2.00, 6.50, 400, 50, '用于小儿感冒引起的发热、鼻塞等'),
(13, '妇科千金片', 'D013', '妇科用药', '0.32g*108片', '盒', '株洲千金药业股份有限公司', 8.00, 22.00, 160, 20, '用于慢性盆腔炎等妇科炎症'),
(14, '硝苯地平控释片', 'D014', '降压药', '30mg*7片', '盒', '拜耳医药保健有限公司', 9.00, 25.00, 190, 20, '用于高血压、心绞痛'),
(15, '蒙脱石散', 'D015', '止泻药', '3g*10袋', '盒', '博福-益普生制药有限公司', 4.50, 13.00, 320, 30, '用于急慢性腹泻');

-- 处方数据
INSERT INTO prescription (id, prescription_no, patient_id, patient_name, doctor_id, doctor_name, medical_record_id, total_amount, status) VALUES
(1, 'RX20260201001', 1, '张三', 2, '张建国', 1, 27.80, 1),
(2, 'RX20260201002', 2, '李四', 2, '张建国', 2, 22.50, 1),
(3, 'RX20260201003', 3, '王芳', 5, '赵秀英', 3, 22.00, 1),
(4, 'RX20260201004', 4, '赵刚', 2, '张建国', 4, 11.00, 1),
(5, 'RX20260202001', 5, '孙小美', 4, '王丽华', 5, 6.50, 1),
(6, 'RX20260202002', 6, '周磊', 2, '张建国', 6, 51.00, 1),
(7, 'RX20260202003', 7, '吴静', 8, '孙海燕', 7, 9.80, 1),
(8, 'RX20260203001', 8, '郑浩', 6, '刘志远', 8, 28.00, 1),
(9, 'RX20260203002', 10, '刘敏', 2, '张建国', 9, 38.00, 0),
(10, 'RX20260204001', 11, '陈晨', 2, '张建国', 10, 35.00, 1),
(11, 'RX20260205001', 13, '黄建华', 2, '张建国', 11, 8.50, 0);

-- 处方明细数据
INSERT INTO prescription_detail (prescription_id, drug_id, drug_name, specification, quantity, dosage, frequency, unit_price, amount) VALUES
(1, 5, '头孢克洛胶囊', '0.25g*12粒', 1, '每次0.25g', '每日3次', 15.00, 15.00),
(1, 2, '布洛芬缓释胶囊', '0.3g*20粒', 1, '每次0.3g', '发热时服用', 12.80, 12.80),
(2, 3, '氨氯地平片', '5mg*14片', 1, '每次5mg', '每日1次', 22.50, 22.50),
(3, 13, '妇科千金片', '0.32g*108片', 1, '每次0.32g*6片', '每日3次', 22.00, 22.00),
(4, 4, '二甲双胍片', '0.5g*20片', 1, '每次0.5g', '每日2次', 11.00, 11.00),
(5, 12, '小儿氨酚黄那敏颗粒', '6g*10袋', 1, '每次半袋', '每日3次', 6.50, 6.50),
(6, 6, '阿司匹林肠溶片', '100mg*30片', 1, '每次100mg', '每日1次', 16.00, 16.00),
(6, 7, '阿托伐他汀钙片', '20mg*7片', 1, '每次20mg', '每晚1次', 35.00, 35.00),
(7, 8, '氯雷他定片', '10mg*6片', 1, '每次10mg', '每日1次', 9.80, 9.80),
(8, 11, '塞来昔布胶囊', '200mg*6粒', 1, '每次200mg', '每日1次', 28.00, 28.00),
(9, 10, '左甲状腺素钠片', '50μg*100片', 1, '每次50μg', '每日1次', 38.00, 38.00),
(10, 7, '阿托伐他汀钙片', '20mg*7片', 1, '每次20mg', '每晚1次', 35.00, 35.00),
(11, 1, '阿莫西林胶囊', '0.25g*24粒', 1, '每次0.5g', '每日3次', 8.50, 8.50);

-- 药品入库数据
INSERT INTO drug_inbound (id, inbound_no, drug_id, drug_name, quantity, unit_price, total_amount, supplier, batch_no, production_date, expiry_date, operator_id, operator_name, remark) VALUES
(1, 'IN20260101001', 1, '阿莫西林胶囊', 200, 3.50, 700.00, '华北制药经销商', 'B20260101', '2025-10-01', '2027-10-01', 12, '刘药师', '常规补货'),
(2, 'IN20260101002', 2, '布洛芬缓释胶囊', 150, 5.00, 750.00, '天津史克经销商', 'B20260102', '2025-11-15', '2027-11-15', 12, '刘药师', '常规补货'),
(3, 'IN20260101003', 3, '氨氯地平片', 100, 8.00, 800.00, '辉瑞经销商', 'B20260103', '2025-09-20', '2027-09-20', 13, '陈药师', ''),
(4, 'IN20260110001', 4, '二甲双胍片', 120, 4.00, 480.00, '施贵宝经销商', 'B20260104', '2025-10-10', '2027-10-10', 12, '刘药师', ''),
(5, 'IN20260110002', 5, '头孢克洛胶囊', 180, 6.00, 1080.00, '礼来经销商', 'B20260105', '2025-12-01', '2027-12-01', 12, '刘药师', '冬季流感高峰备货'),
(6, 'IN20260115001', 6, '阿司匹林肠溶片', 200, 5.50, 1100.00, '拜耳经销商', 'B20260106', '2025-08-15', '2027-08-15', 13, '陈药师', ''),
(7, 'IN20260115002', 7, '阿托伐他汀钙片', 80, 12.00, 960.00, '辉瑞经销商', 'B20260107', '2025-11-01', '2027-11-01', 13, '陈药师', ''),
(8, 'IN20260120001', 8, '氯雷他定片', 100, 3.00, 300.00, '先灵葆雅经销商', 'B20260108', '2025-10-20', '2027-10-20', 12, '刘药师', ''),
(9, 'IN20260120002', 9, '奥美拉唑肠溶胶囊', 90, 7.00, 630.00, '阿斯利康经销商', 'B20260109', '2025-09-05', '2027-09-05', 12, '刘药师', ''),
(10, 'IN20260125001', 10, '左甲状腺素钠片', 60, 15.00, 900.00, '默克经销商', 'B20260110', '2025-07-10', '2027-07-10', 13, '陈药师', ''),
(11, 'IN20260125002', 11, '塞来昔布胶囊', 80, 10.00, 800.00, '辉瑞经销商', 'B20260111', '2025-11-20', '2027-11-20', 12, '刘药师', ''),
(12, 'IN20260130001', 12, '小儿氨酚黄那敏颗粒', 200, 2.00, 400.00, '华润三九经销商', 'B20260112', '2025-12-10', '2027-12-10', 13, '陈药师', '儿科用药备货'),
(13, 'IN20260130002', 13, '妇科千金片', 80, 8.00, 640.00, '千金药业经销商', 'B20260113', '2025-10-25', '2027-10-25', 12, '刘药师', ''),
(14, 'IN20260201001', 14, '硝苯地平控释片', 100, 9.00, 900.00, '拜耳经销商', 'B20260114', '2025-09-15', '2027-09-15', 13, '陈药师', ''),
(15, 'IN20260201002', 15, '蒙脱石散', 150, 4.50, 675.00, '益普生经销商', 'B20260115', '2025-11-05', '2027-11-05', 12, '刘药师', '');

-- 药品出库数据
INSERT INTO drug_outbound (id, outbound_no, drug_id, drug_name, quantity, prescription_id, patient_name, operator_id, operator_name, remark) VALUES
(1, 'OUT20260201001', 5, '头孢克洛胶囊', 1, 1, '张三', 12, '刘药师', '处方发药'),
(2, 'OUT20260201002', 2, '布洛芬缓释胶囊', 1, 1, '张三', 12, '刘药师', '处方发药'),
(3, 'OUT20260201003', 3, '氨氯地平片', 1, 2, '李四', 13, '陈药师', '处方发药'),
(4, 'OUT20260201004', 13, '妇科千金片', 1, 3, '王芳', 12, '刘药师', '处方发药'),
(5, 'OUT20260201005', 4, '二甲双胍片', 1, 4, '赵刚', 13, '陈药师', '处方发药'),
(6, 'OUT20260202001', 12, '小儿氨酚黄那敏颗粒', 1, 5, '孙小美', 12, '刘药师', '处方发药'),
(7, 'OUT20260202002', 6, '阿司匹林肠溶片', 1, 6, '周磊', 12, '刘药师', '处方发药'),
(8, 'OUT20260202003', 7, '阿托伐他汀钙片', 1, 6, '周磊', 12, '刘药师', '处方发药'),
(9, 'OUT20260202004', 8, '氯雷他定片', 1, 7, '吴静', 13, '陈药师', '处方发药'),
(10, 'OUT20260203001', 11, '塞来昔布胶囊', 1, 8, '郑浩', 12, '刘药师', '处方发药'),
(11, 'OUT20260204001', 7, '阿托伐他汀钙片', 1, 10, '陈晨', 13, '陈药师', '处方发药');

-- 收费账单数据
INSERT INTO billing (id, bill_no, patient_id, patient_name, total_amount, paid_amount, pay_type, status, remark) VALUES
(1, 'BILL20260201001', 1, '张三', 42.80, 42.80, 0, 1, '含挂号费15元'),
(2, 'BILL20260201002', 2, '李四', 37.50, 37.50, 1, 1, '医保结算'),
(3, 'BILL20260201003', 3, '王芳', 42.00, 42.00, 3, 1, '微信支付'),
(4, 'BILL20260201004', 4, '赵刚', 26.00, 26.00, 1, 1, '医保结算'),
(5, 'BILL20260202001', 5, '孙小美', 21.50, 21.50, 0, 1, '现金支付'),
(6, 'BILL20260202002', 6, '周磊', 66.00, 66.00, 1, 1, '医保结算'),
(7, 'BILL20260202003', 7, '吴静', 19.80, 19.80, 4, 1, '支付宝支付'),
(8, 'BILL20260203001', 8, '郑浩', 48.00, 48.00, 2, 1, '银行卡支付'),
(9, 'BILL20260203002', 9, '钱多多', 15.00, 0, NULL, 0, '仅挂号费，待就诊'),
(10, 'BILL20260203003', 10, '刘敏', 53.00, 53.00, 1, 1, '医保结算'),
(11, 'BILL20260204001', 11, '陈晨', 50.00, 50.00, 3, 1, '微信支付'),
(12, 'BILL20260204002', 12, '杨洋', 25.00, 0, NULL, 0, '仅挂号费，待就诊'),
(13, 'BILL20260205001', 13, '黄建华', 23.50, 23.50, 1, 1, '医保结算'),
(14, 'BILL20260205002', 14, '许文静', 20.00, 0, NULL, 0, '仅挂号费，待就诊'),
(15, 'BILL20260205003', 15, '何军', 20.00, 0, NULL, 0, '仅挂号费，待就诊');

-- 账单明细数据
INSERT INTO billing_detail (billing_id, item_name, item_type, quantity, unit_price, amount) VALUES
(1, '内科挂号费', '挂号费', 1, 15.00, 15.00),
(1, '头孢克洛胶囊', '药品费', 1, 15.00, 15.00),
(1, '布洛芬缓释胶囊', '药品费', 1, 12.80, 12.80),
(2, '内科挂号费', '挂号费', 1, 15.00, 15.00),
(2, '氨氯地平片', '药品费', 1, 22.50, 22.50),
(3, '妇产科挂号费', '挂号费', 1, 20.00, 20.00),
(3, '妇科千金片', '药品费', 1, 22.00, 22.00),
(4, '内科挂号费', '挂号费', 1, 15.00, 15.00),
(4, '二甲双胍片', '药品费', 1, 11.00, 11.00),
(5, '儿科挂号费', '挂号费', 1, 15.00, 15.00),
(5, '小儿氨酚黄那敏颗粒', '药品费', 1, 6.50, 6.50),
(6, '内科挂号费', '挂号费', 1, 15.00, 15.00),
(6, '阿司匹林肠溶片', '药品费', 1, 16.00, 16.00),
(6, '阿托伐他汀钙片', '药品费', 1, 35.00, 35.00),
(7, '皮肤科挂号费', '挂号费', 1, 10.00, 10.00),
(7, '氯雷他定片', '药品费', 1, 9.80, 9.80),
(8, '骨科挂号费', '挂号费', 1, 20.00, 20.00),
(8, '塞来昔布胶囊', '药品费', 1, 28.00, 28.00),
(10, '内科挂号费', '挂号费', 1, 15.00, 15.00),
(10, '左甲状腺素钠片', '药品费', 1, 38.00, 38.00),
(11, '内科挂号费', '挂号费', 1, 15.00, 15.00),
(11, '阿托伐他汀钙片', '药品费', 1, 35.00, 35.00),
(13, '内科挂号费', '挂号费', 1, 15.00, 15.00),
(13, '阿莫西林胶囊', '药品费', 1, 8.50, 8.50);

-- 公告数据
INSERT INTO notice (id, title, content, type, publisher_id, publisher_name, status) VALUES
(1, '关于2026年春节期间门诊安排的通知', '各科室：\n根据国家法定节假日安排，2026年春节期间（1月28日至2月3日）门诊安排如下：\n1. 急诊科24小时正常接诊\n2. 内科、外科、儿科每日安排值班医生\n3. 其他科室2月4日起恢复正常门诊\n请各科室做好值班安排。', 1, 1, '超级管理员', 1),
(2, '关于启用新版医院信息管理系统的通知', '全体员工：\n我院新版信息管理系统已于2026年2月1日正式上线运行，请全体员工尽快熟悉新系统操作流程。如有问题请联系信息科。\n初始密码为123456，请及时修改。', 1, 1, '超级管理员', 1),
(3, '2026年第一季度药品盘点通知', '药房全体人员：\n定于2026年3月1日进行第一季度药品盘点工作，请药房提前做好准备：\n1. 整理药品存放位置\n2. 核对系统库存与实际库存\n3. 清理过期药品\n盘点期间药房正常营业。', 0, 1, '超级管理员', 1),
(4, '关于开展医护人员急救技能培训的公告', '各科室医护人员：\n为提升我院医护人员急救技能水平，定于2026年2月20日至22日在学术报告厅举办急救技能培训班。内容包括心肺复苏、气道管理、除颤器使用等。请各科室安排人员轮流参加。', 1, 1, '超级管理员', 1),
(5, '院感防控工作要求', '全体员工：\n冬春季是呼吸道传染病高发季节，请严格执行以下院感防控措施：\n1. 规范手卫生，严格执行七步洗手法\n2. 正确佩戴医用外科口罩\n3. 做好病区消毒通风工作\n4. 发现疑似传染病患者及时上报', 0, 1, '超级管理员', 1),
(6, '关于调整门诊挂号费标准的通知', '根据上级主管部门文件精神，自2026年3月1日起调整部分科室挂号费标准。具体标准另行通知，请各收费窗口做好系统调整准备。', 0, 1, '超级管理员', 0);

-- 系统日志数据
INSERT INTO sys_log (user_id, username, operation, method, params, ip, create_time) VALUES
(1, 'admin', '用户登录', 'POST /api/auth/login', '{"username":"admin"}', '192.168.1.100', '2026-02-01 08:00:00'),
(2, 'zhangjianguo', '用户登录', 'POST /api/auth/login', '{"username":"zhangjianguo"}', '192.168.1.101', '2026-02-01 08:15:00'),
(1, 'admin', '新增用户', 'POST /api/user', '{"username":"nurse_li","name":"李小护"}', '192.168.1.100', '2026-02-01 08:30:00'),
(2, 'zhangjianguo', '新增挂号', 'POST /api/registration', '{"patientId":1,"departmentId":1}', '192.168.1.101', '2026-02-01 08:35:00'),
(2, 'zhangjianguo', '新增病历', 'POST /api/medical-record', '{"patientId":1}', '192.168.1.101', '2026-02-01 09:00:00'),
(2, 'zhangjianguo', '开具处方', 'POST /api/prescription', '{"patientId":1}', '192.168.1.101', '2026-02-01 09:10:00'),
(12, 'pharm_liu', '用户登录', 'POST /api/auth/login', '{"username":"pharm_liu"}', '192.168.1.102', '2026-02-01 09:15:00'),
(12, 'pharm_liu', '药品入库', 'POST /api/drug/inbound', '{"drugId":1,"quantity":200}', '192.168.1.102', '2026-02-01 09:20:00'),
(12, 'pharm_liu', '处方发药', 'PUT /api/prescription/1/dispense', '{}', '192.168.1.102', '2026-02-01 09:30:00'),
(14, 'fin_zhang', '用户登录', 'POST /api/auth/login', '{"username":"fin_zhang"}', '192.168.1.103', '2026-02-01 10:00:00'),
(14, 'fin_zhang', '收费结算', 'PUT /api/billing/1/pay', '{"payType":0}', '192.168.1.103', '2026-02-01 10:05:00'),
(1, 'admin', '修改系统设置', 'PUT /api/system/setting', '{}', '192.168.1.100', '2026-02-01 11:00:00'),
(1, 'admin', '发布公告', 'POST /api/notice', '{"title":"关于2026年春节期间门诊安排的通知"}', '192.168.1.100', '2026-02-01 14:00:00'),
(2, 'zhangjianguo', '查看患者列表', 'GET /api/patient', '{"page":1,"size":10}', '192.168.1.101', '2026-02-02 08:00:00'),
(13, 'pharm_chen', '用户登录', 'POST /api/auth/login', '{"username":"pharm_chen"}', '192.168.1.104', '2026-02-02 08:30:00');

-- 药品图片（按剂型匹配实拍图，胶囊/片剂/颗粒散剂）
UPDATE drug SET image='drug/01.jpg' WHERE id=1;
UPDATE drug SET image='drug/02.jpg' WHERE id=2;
UPDATE drug SET image='drug/04.jpg' WHERE id=3;
UPDATE drug SET image='drug/05.jpg' WHERE id=4;
UPDATE drug SET image='drug/03.jpg' WHERE id=5;
UPDATE drug SET image='drug/06.jpg' WHERE id=6;
UPDATE drug SET image='drug/04.jpg' WHERE id=7;
UPDATE drug SET image='drug/05.jpg' WHERE id=8;
UPDATE drug SET image='drug/01.jpg' WHERE id=9;
UPDATE drug SET image='drug/06.jpg' WHERE id=10;
UPDATE drug SET image='drug/02.jpg' WHERE id=11;
UPDATE drug SET image='drug/07.jpg' WHERE id=12;
UPDATE drug SET image='drug/04.jpg' WHERE id=13;
UPDATE drug SET image='drug/05.jpg' WHERE id=14;
UPDATE drug SET image='drug/08.jpg' WHERE id=15;

-- 头像（3 张实拍人像轮换）
UPDATE sys_user SET avatar='avatar/a1.jpg' WHERE id=1;
UPDATE sys_user SET avatar='avatar/a2.jpg' WHERE id=2;
UPDATE sys_user SET avatar='avatar/a3.jpg' WHERE id=3;
UPDATE sys_user SET avatar='avatar/a1.jpg' WHERE id=4;
UPDATE sys_user SET avatar='avatar/a2.jpg' WHERE id=5;
UPDATE sys_user SET avatar='avatar/a3.jpg' WHERE id=6;
UPDATE sys_user SET avatar='avatar/a1.jpg' WHERE id=7;
UPDATE sys_user SET avatar='avatar/a2.jpg' WHERE id=8;
UPDATE sys_user SET avatar='avatar/a3.jpg' WHERE id=9;
UPDATE sys_user SET avatar='avatar/a1.jpg' WHERE id=10;
UPDATE sys_user SET avatar='avatar/a2.jpg' WHERE id=11;
UPDATE sys_user SET avatar='avatar/a3.jpg' WHERE id=12;
UPDATE sys_user SET avatar='avatar/a1.jpg' WHERE id=13;
UPDATE sys_user SET avatar='avatar/a2.jpg' WHERE id=14;
UPDATE sys_user SET avatar='avatar/a3.jpg' WHERE id=15;
UPDATE patient SET avatar='avatar/a1.jpg' WHERE id=1;
UPDATE patient SET avatar='avatar/a2.jpg' WHERE id=2;
UPDATE patient SET avatar='avatar/a3.jpg' WHERE id=3;
UPDATE patient SET avatar='avatar/a1.jpg' WHERE id=4;
UPDATE patient SET avatar='avatar/a2.jpg' WHERE id=5;
UPDATE patient SET avatar='avatar/a3.jpg' WHERE id=6;
UPDATE patient SET avatar='avatar/a1.jpg' WHERE id=7;
UPDATE patient SET avatar='avatar/a2.jpg' WHERE id=8;
UPDATE patient SET avatar='avatar/a3.jpg' WHERE id=9;
UPDATE patient SET avatar='avatar/a1.jpg' WHERE id=10;
UPDATE patient SET avatar='avatar/a2.jpg' WHERE id=11;
UPDATE patient SET avatar='avatar/a3.jpg' WHERE id=12;
UPDATE patient SET avatar='avatar/a1.jpg' WHERE id=13;
UPDATE patient SET avatar='avatar/a2.jpg' WHERE id=14;
UPDATE patient SET avatar='avatar/a3.jpg' WHERE id=15;
