-- 汽车4S店售后工单与配件库存联动系统数据库
CREATE DATABASE IF NOT EXISTS dealership_service DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE dealership_service;

-- ==================== 用户与权限 ====================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    created_by BIGINT COMMENT '创建人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT COMMENT '更新人',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_username (username),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(255) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    created_by BIGINT COMMENT '创建人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT COMMENT '更新人',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ==================== 客户与车辆 ====================

-- 客户表
CREATE TABLE IF NOT EXISTS customer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    real_name VARCHAR(50) NOT NULL COMMENT '客户姓名',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    gender TINYINT COMMENT '性别：0-女，1-男',
    id_card VARCHAR(18) COMMENT '身份证号',
    address VARCHAR(255) COMMENT '地址',
    email VARCHAR(100) COMMENT '邮箱',
    openid VARCHAR(100) COMMENT '微信openid',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_phone (phone),
    INDEX idx_openid (openid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表';

-- 车辆表
CREATE TABLE IF NOT EXISTS vehicle (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    plate_number VARCHAR(20) NOT NULL COMMENT '车牌号',
    vin VARCHAR(50) COMMENT '车架号',
    engine_number VARCHAR(50) COMMENT '发动机号',
    brand VARCHAR(50) COMMENT '品牌',
    model VARCHAR(50) COMMENT '型号',
    color VARCHAR(20) COMMENT '颜色',
    production_date DATE COMMENT '生产日期',
    purchase_date DATE COMMENT '购买日期',
    mileage INT DEFAULT 0 COMMENT '行驶里程(公里)',
    last_maintenance_date DATE COMMENT '上次保养日期',
    remark VARCHAR(255) COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_customer_id (customer_id),
    INDEX idx_plate_number (plate_number),
    INDEX idx_vin (vin)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆表';

-- ==================== 工单管理 ====================

-- 工单表
CREATE TABLE IF NOT EXISTS work_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '工单号',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    receptionist_id BIGINT NOT NULL COMMENT '接待员ID',
    technician_id BIGINT COMMENT '技师ID',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-已接车，IN_PROGRESS-维修中，PENDING_INSPECTION-待质检，COMPLETED-已完成，CANCELLED-已取消',
    fault_description TEXT COMMENT '故障描述',
    estimated_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '预估金额',
    actual_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '实际金额',
    material_cost DECIMAL(10,2) DEFAULT 0.00 COMMENT '材料费',
    labor_cost DECIMAL(10,2) DEFAULT 0.00 COMMENT '工时费',
    reception_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '接车时间',
    start_time DATETIME COMMENT '开始维修时间',
    pending_inspection_time DATETIME COMMENT '待质检时间',
    completed_time DATETIME COMMENT '完成时间',
    expected_completion_time DATETIME COMMENT '预计完成时间',
    remark VARCHAR(500) COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_order_no (order_no),
    INDEX idx_customer_id (customer_id),
    INDEX idx_vehicle_id (vehicle_id),
    INDEX idx_technician_id (technician_id),
    INDEX idx_status (status),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单表';

-- 工单状态流转记录
CREATE TABLE IF NOT EXISTS work_order_status_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL COMMENT '工单ID',
    from_status VARCHAR(20) COMMENT '原状态',
    to_status VARCHAR(20) NOT NULL COMMENT '目标状态',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    remark VARCHAR(255) COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单状态流转记录';

-- ==================== 维修项目 ====================

-- 维修项目字典表
CREATE TABLE IF NOT EXISTS repair_item_dict (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_code VARCHAR(50) NOT NULL UNIQUE COMMENT '项目编码',
    item_name VARCHAR(100) NOT NULL COMMENT '项目名称',
    category VARCHAR(50) COMMENT '项目分类',
    standard_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '标准价格',
    standard_hours DECIMAL(5,2) DEFAULT 0.00 COMMENT '标准工时',
    description VARCHAR(255) COMMENT '项目描述',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    sort INT DEFAULT 0 COMMENT '排序',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修项目字典表';

-- 工单维修项目表
CREATE TABLE IF NOT EXISTS work_order_repair_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL COMMENT '工单ID',
    item_dict_id BIGINT COMMENT '项目字典ID（可为空，自定义项目）',
    item_name VARCHAR(100) NOT NULL COMMENT '项目名称',
    item_type TINYINT DEFAULT 1 COMMENT '类型：1-预估项目，2-实际项目',
    labor_hours DECIMAL(5,2) DEFAULT 0.00 COMMENT '工时数',
    labor_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '工时单价',
    labor_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '工时费金额',
    quantity INT DEFAULT 1 COMMENT '数量',
    unit_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
    technician_id BIGINT COMMENT '技师ID',
    technician_name VARCHAR(50) COMMENT '技师姓名',
    remark VARCHAR(255) COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_order_id (order_id),
    INDEX idx_item_type (item_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单维修项目表';

-- ==================== 配件库存 ====================

-- 配件表
CREATE TABLE IF NOT EXISTS part (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    part_code VARCHAR(50) NOT NULL UNIQUE COMMENT '配件编码',
    part_name VARCHAR(100) NOT NULL COMMENT '配件名称',
    category VARCHAR(50) COMMENT '配件分类',
    brand VARCHAR(50) COMMENT '品牌',
    specification VARCHAR(100) COMMENT '规格型号',
    unit VARCHAR(20) DEFAULT '个' COMMENT '单位',
    retail_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '零售价',
    cost_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '成本价',
    min_stock INT DEFAULT 10 COMMENT '最低库存预警值',
    max_stock INT DEFAULT 100 COMMENT '最高库存',
    description VARCHAR(500) COMMENT '配件描述',
    image VARCHAR(255) COMMENT '图片',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_part_code (part_code),
    INDEX idx_category (category),
    INDEX idx_part_name (part_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配件表';

-- 库存表
CREATE TABLE IF NOT EXISTS inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    part_id BIGINT NOT NULL COMMENT '配件ID',
    warehouse_id BIGINT DEFAULT 1 COMMENT '仓库ID',
    quantity INT DEFAULT 0 COMMENT '库存数量',
    locked_quantity INT DEFAULT 0 COMMENT '锁定数量',
    available_quantity INT DEFAULT 0 COMMENT '可用数量',
    last_in_time DATETIME COMMENT '最后入库时间',
    last_out_time DATETIME COMMENT '最后出库时间',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_part_warehouse (part_id, warehouse_id),
    INDEX idx_part_id (part_id),
    INDEX idx_available_quantity (available_quantity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 出入库记录表
CREATE TABLE IF NOT EXISTS inventory_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    record_no VARCHAR(50) NOT NULL UNIQUE COMMENT '记录编号',
    part_id BIGINT NOT NULL COMMENT '配件ID',
    order_id BIGINT COMMENT '关联工单ID',
    purchase_order_id BIGINT COMMENT '关联采购单ID',
    type TINYINT NOT NULL COMMENT '类型：1-入库，2-出库，3-盘点',
    sub_type VARCHAR(20) COMMENT '子类型：PURCHASE-采购入库，RETURN-退货入库，USE-使用出库，SALE-销售出库，CHECK-盘点',
    quantity INT NOT NULL COMMENT '数量',
    before_quantity INT COMMENT '操作前数量',
    after_quantity INT COMMENT '操作后数量',
    unit_price DECIMAL(10,2) COMMENT '单价',
    total_amount DECIMAL(10,2) COMMENT '总金额',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    remark VARCHAR(255) COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_part_id (part_id),
    INDEX idx_order_id (order_id),
    INDEX idx_type (type),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出入库记录表';

-- 工单配件耗用表
CREATE TABLE IF NOT EXISTS work_order_part (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL COMMENT '工单ID',
    part_id BIGINT NOT NULL COMMENT '配件ID',
    part_code VARCHAR(50) COMMENT '配件编码',
    part_name VARCHAR(100) COMMENT '配件名称',
    specification VARCHAR(100) COMMENT '规格型号',
    quantity INT DEFAULT 1 COMMENT '数量',
    unit_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
    inventory_record_id BIGINT COMMENT '出入库记录ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_order_id (order_id),
    INDEX idx_part_id (part_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单配件耗用表';

-- ==================== 采购管理 ====================

-- 采购申请表
CREATE TABLE IF NOT EXISTS purchase_request (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_no VARCHAR(50) NOT NULL UNIQUE COMMENT '申请单号',
    part_id BIGINT NOT NULL COMMENT '配件ID',
    part_code VARCHAR(50) COMMENT '配件编码',
    part_name VARCHAR(100) COMMENT '配件名称',
    request_quantity INT NOT NULL COMMENT '申请数量',
    current_stock INT COMMENT '当前库存',
    min_stock INT COMMENT '最低库存',
    reason VARCHAR(255) COMMENT '申请原因',
    order_id BIGINT COMMENT '关联工单ID',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待审批，APPROVED-已批准，REJECTED-已拒绝，PURCHASED-已采购',
    requester_id BIGINT COMMENT '申请人ID',
    requester_name VARCHAR(50) COMMENT '申请人姓名',
    approver_id BIGINT COMMENT '审批人ID',
    approver_name VARCHAR(50) COMMENT '审批人姓名',
    approve_remark VARCHAR(255) COMMENT '审批备注',
    approve_time DATETIME COMMENT '审批时间',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_request_no (request_no),
    INDEX idx_part_id (part_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购申请表';

-- 采购单表
CREATE TABLE IF NOT EXISTS purchase_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_no VARCHAR(50) NOT NULL UNIQUE COMMENT '采购单号',
    request_id BIGINT COMMENT '关联采购申请ID',
    supplier_name VARCHAR(100) COMMENT '供应商名称',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '采购总金额',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待入库，PARTIAL-部分入库，COMPLETED-已完成，CANCELLED-已取消',
    purchaser_id BIGINT COMMENT '采购人ID',
    purchaser_name VARCHAR(50) COMMENT '采购人姓名',
    remark VARCHAR(255) COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_purchase_no (purchase_no),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购单表';

-- 采购单明细表
CREATE TABLE IF NOT EXISTS purchase_order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_order_id BIGINT NOT NULL COMMENT '采购单ID',
    part_id BIGINT NOT NULL COMMENT '配件ID',
    part_code VARCHAR(50) COMMENT '配件编码',
    part_name VARCHAR(100) COMMENT '配件名称',
    specification VARCHAR(100) COMMENT '规格型号',
    quantity INT DEFAULT 1 COMMENT '采购数量',
    unit_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
    received_quantity INT DEFAULT 0 COMMENT '已入库数量',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_purchase_order_id (purchase_order_id),
    INDEX idx_part_id (part_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购单明细表';

-- ==================== 库存预警 ====================

-- 库存预警记录表
CREATE TABLE IF NOT EXISTS inventory_alert (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    part_id BIGINT NOT NULL COMMENT '配件ID',
    part_code VARCHAR(50) COMMENT '配件编码',
    part_name VARCHAR(100) COMMENT '配件名称',
    current_quantity INT COMMENT '当前库存',
    min_stock INT COMMENT '最低库存',
    alert_type TINYINT DEFAULT 1 COMMENT '预警类型：1-库存不足，2-库存过剩',
    status TINYINT DEFAULT 0 COMMENT '状态：0-未处理，1-已处理',
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(50) COMMENT '处理人姓名',
    handle_time DATETIME COMMENT '处理时间',
    handle_remark VARCHAR(255) COMMENT '处理备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_part_id (part_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存预警记录表';

-- ==================== 账单与支付 ====================

-- 账单表
CREATE TABLE IF NOT EXISTS bill (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bill_no VARCHAR(50) NOT NULL UNIQUE COMMENT '账单号',
    order_id BIGINT NOT NULL COMMENT '工单ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    material_cost DECIMAL(10,2) DEFAULT 0.00 COMMENT '材料费',
    labor_cost DECIMAL(10,2) DEFAULT 0.00 COMMENT '工时费',
    discount_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
    paid_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '已付金额',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-待支付，PARTIAL-部分支付，PAID-已支付，CANCELLED-已取消',
    payment_method VARCHAR(20) COMMENT '支付方式：WECHAT-微信支付，ALIPAY-支付宝，CASH-现金，CARD-刷卡',
    paid_time DATETIME COMMENT '支付时间',
    remark VARCHAR(255) COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_bill_no (bill_no),
    INDEX idx_order_id (order_id),
    INDEX idx_customer_id (customer_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账单表';

-- 支付记录表
CREATE TABLE IF NOT EXISTS payment_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_no VARCHAR(50) NOT NULL UNIQUE COMMENT '支付流水号',
    bill_id BIGINT NOT NULL COMMENT '账单ID',
    order_id BIGINT NOT NULL COMMENT '工单ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    payment_method VARCHAR(20) COMMENT '支付方式',
    amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '支付金额',
    transaction_id VARCHAR(100) COMMENT '第三方交易号',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING-处理中，SUCCESS-成功，FAILED-失败，REFUND-已退款',
    remark VARCHAR(255) COMMENT '备注',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_payment_no (payment_no),
    INDEX idx_bill_id (bill_id),
    INDEX idx_order_id (order_id),
    INDEX idx_transaction_id (transaction_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- ==================== 客户评价 ====================

-- 评价表
CREATE TABLE IF NOT EXISTS review (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL COMMENT '工单ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    technician_id BIGINT COMMENT '技师ID',
    rating TINYINT DEFAULT 5 COMMENT '评分：1-5分',
    content TEXT COMMENT '评价内容',
    images VARCHAR(1000) COMMENT '图片URL，多个用逗号分隔',
    is_anonymous TINYINT DEFAULT 0 COMMENT '是否匿名：0-否，1-是',
    reply_content TEXT COMMENT '回复内容',
    reply_time DATETIME COMMENT '回复时间',
    replier_id BIGINT COMMENT '回复人ID',
    status TINYINT DEFAULT 1 COMMENT '状态：0-隐藏，1-显示',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_order_id (order_id),
    INDEX idx_customer_id (customer_id),
    INDEX idx_technician_id (technician_id),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- ==================== 通知消息 ====================

-- 通知表
CREATE TABLE IF NOT EXISTS notification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL COMMENT '标题',
    content VARCHAR(500) COMMENT '内容',
    type VARCHAR(20) DEFAULT 'SYSTEM' COMMENT '类型：SYSTEM-系统通知，INVENTORY-库存预警，ORDER-工单通知，PAYMENT-支付通知',
    receiver_type VARCHAR(20) DEFAULT 'ALL' COMMENT '接收者类型：ALL-全部，USER-指定用户，ROLE-指定角色，CUSTOMER-客户',
    receiver_id BIGINT COMMENT '接收者ID',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
    read_time DATETIME COMMENT '阅读时间',
    related_type VARCHAR(20) COMMENT '关联类型',
    related_id BIGINT COMMENT '关联ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_receiver_id (receiver_id),
    INDEX idx_type (type),
    INDEX idx_is_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

-- ==================== 初始化数据 ====================

-- 初始化角色
INSERT INTO sys_role (role_name, role_code, description) VALUES 
('超级管理员', 'SUPER_ADMIN', '系统超级管理员'),
('管理员', 'ADMIN', '门店管理员'),
('接待员', 'RECEPTIONIST', '前台接待员'),
('技师', 'TECHNICIAN', '维修技师'),
('配件管理员', 'PARTS_MANAGER', '配件管理员');

-- 初始化管理员用户（密码：admin123）
INSERT INTO sys_user (username, password, real_name, phone, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', '13800138000', 1);

-- 关联管理员角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 初始化维修项目字典
INSERT INTO repair_item_dict (item_code, item_name, category, standard_price, standard_hours, description, sort) VALUES 
('MI001', '常规保养', '保养', 500.00, 2.00, '更换机油机滤常规保养', 1),
('MI002', '大保养', '保养', 1500.00, 4.00, '更换机油三滤大保养', 2),
('MI003', '更换刹车片', '制动系统', 300.00, 1.50, '更换刹车片工时费', 3),
('MI004', '更换刹车盘', '制动系统', 500.00, 2.00, '更换刹车盘工时费', 4),
('MI005', '更换机油', '保养', 100.00, 0.50, '更换机油工时费', 5),
('MI006', '更换轮胎', '轮胎', 80.00, 0.50, '单条轮胎更换工时费', 6),
('MI007', '四轮定位', '轮胎', 200.00, 1.00, '四轮定位检测调整', 7),
('MI008', '更换电瓶', '电气系统', 50.00, 0.50, '更换电瓶工时费', 8),
('MI009', '更换火花塞', '点火系统', 120.00, 1.00, '更换火花塞工时费', 9),
('MI010', '空调检修', '空调系统', 150.00, 1.50, '空调系统检测维修', 10);

-- 初始化配件数据
INSERT INTO part (part_code, part_name, category, brand, specification, unit, retail_price, cost_price, min_stock, max_stock, description) VALUES 
('P001', '全合成机油 5W-30', '油品', '美孚', '4L', '桶', 380.00, 260.00, 20, 100, '美孚一号全合成机油'),
('P002', '机油滤清器', '滤清器', '博世', '通用型', '个', 50.00, 25.00, 50, 200, '高品质机油滤清器'),
('P003', '空气滤清器', '滤清器', '博世', '通用型', '个', 60.00, 30.00, 40, 150, '高品质空气滤清器'),
('P004', '空调滤清器', '滤清器', '博世', '活性炭', '个', 80.00, 40.00, 30, 100, '活性炭空调滤清器'),
('P005', '前刹车片', '制动系统', '布雷博', '通用型', '套', 680.00, 450.00, 15, 50, '高性能前刹车片'),
('P006', '后刹车片', '制动系统', '布雷博', '通用型', '套', 580.00, 380.00, 15, 50, '高性能后刹车片'),
('P007', '火花塞', '点火系统', 'NGK', '铱金', '支', 120.00, 75.00, 30, 100, 'NGK铱金火花塞'),
('P008', '蓄电池', '电气系统', '瓦尔塔', '60AH', '个', 580.00, 420.00, 10, 30, '瓦尔塔免维护蓄电池'),
('P009', '轮胎 225/60R16', '轮胎', '米其林', '225/60R16', '条', 850.00, 600.00, 8, 20, '米其林静音舒适轮胎'),
('P010', '防冻液', '油品', '壳牌', '4L', '桶', 120.00, 70.00, 20, 80, '壳牌长效防冻液');

-- 初始化库存
INSERT INTO inventory (part_id, warehouse_id, quantity, locked_quantity, available_quantity) VALUES 
(1, 1, 50, 0, 50),
(2, 1, 100, 0, 100),
(3, 1, 80, 0, 80),
(4, 1, 60, 0, 60),
(5, 1, 30, 0, 30),
(6, 1, 25, 0, 25),
(7, 1, 50, 0, 50),
(8, 1, 15, 0, 15),
(9, 1, 12, 0, 12),
(10, 1, 40, 0, 40);
