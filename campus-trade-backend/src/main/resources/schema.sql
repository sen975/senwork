CREATE DATABASE IF NOT EXISTS campus_trade DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE campus_trade;

CREATE TABLE IF NOT EXISTS user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    student_id VARCHAR(50) COMMENT '学号',
    school VARCHAR(100) COMMENT '学校',
    campus VARCHAR(100) COMMENT '校区',
    dormitory VARCHAR(100) COMMENT '宿舍楼',
    verified TINYINT DEFAULT 0 COMMENT '是否已认证 0-未认证 1-已认证',
    credit_score INT DEFAULT 100 COMMENT '信用分',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色 USER-普通用户 ADMIN-管理员',
    status TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除 0-未删除 1-已删除',
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_student_id (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    user_id BIGINT NOT NULL COMMENT '发布用户ID',
    title VARCHAR(200) NOT NULL COMMENT '商品标题',
    description TEXT COMMENT '商品描述',
    price DECIMAL(10, 2) NOT NULL COMMENT '价格',
    original_price DECIMAL(10, 2) COMMENT '原价',
    category VARCHAR(50) COMMENT '分类',
    condition_level VARCHAR(20) COMMENT '新旧程度 全新/几乎全新/轻微使用痕迹/明显使用痕迹',
    images TEXT COMMENT '图片URL列表，JSON格式',
    trade_location VARCHAR(200) COMMENT '交易地点',
    latitude DECIMAL(10, 6) COMMENT '纬度',
    longitude DECIMAL(10, 6) COMMENT '经度',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    want_count INT DEFAULT 0 COMMENT '想要次数',
    status VARCHAR(20) DEFAULT 'OFF_SHELF' COMMENT '状态 ON_SALE-在售 SOLD-已售 OFF_SHELF-下架',
    audit_status VARCHAR(20) DEFAULT 'PENDING' COMMENT '审核状态 PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝',
    audit_comment VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    audit_by BIGINT DEFAULT NULL COMMENT '审核人ID',
    audit_time DATETIME DEFAULT NULL COMMENT '审核时间',
    audit_source VARCHAR(20) DEFAULT 'ADMIN' COMMENT '审核来源 AI/ADMIN',
    ai_audit_reason TEXT COMMENT 'AI审核理由',
    manual_review_recommended TINYINT(1) DEFAULT 0 COMMENT '是否建议人工复核',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_user_id (user_id),
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_audit_status (audit_status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

CREATE TABLE IF NOT EXISTS purchase_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '求购ID',
    user_id BIGINT NOT NULL COMMENT '发布用户ID',
    title VARCHAR(200) NOT NULL COMMENT '求购标题',
    description TEXT COMMENT '求购描述',
    budget_min DECIMAL(10, 2) COMMENT '预算最低价',
    budget_max DECIMAL(10, 2) COMMENT '预算最高价',
    category VARCHAR(50) COMMENT '分类',
    images TEXT COMMENT '参考图片URL列表，JSON格式',
    trade_location VARCHAR(200) COMMENT '期望交易地点',
    latitude DECIMAL(10, 6) COMMENT '纬度',
    longitude DECIMAL(10, 6) COMMENT '经度',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态 ACTIVE-进行中 CLOSED-已关闭',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_user_id (user_id),
    INDEX idx_category (category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='求购表';

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    buyer_id BIGINT NOT NULL COMMENT '买家ID',
    seller_id BIGINT NOT NULL COMMENT '卖家ID',
    product_id BIGINT COMMENT '商品ID',
    request_id BIGINT COMMENT '求购ID',
    product_title VARCHAR(200) COMMENT '商品标题',
    price DECIMAL(10, 2) NOT NULL COMMENT '成交价格',
    trade_location VARCHAR(200) COMMENT '交易地点',
    trade_time DATETIME COMMENT '约定交易时间',
    source_path VARCHAR(255) COMMENT '订单来源路径',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态 PENDING-待交易 CONFIRMED-已确认交易 COMPLETED-已完成 CANCELLED-已取消',
    buyer_confirmed TINYINT DEFAULT 0 COMMENT '买家确认 0-未确认 1-已确认',
    seller_confirmed TINYINT DEFAULT 0 COMMENT '卖家确认 0-未确认 1-已确认',
    payment_status VARCHAR(20) DEFAULT 'UNPAID' COMMENT '支付状态 UNPAID-未付款 PAID-已付款 REFUNDED-已退款',
    refund_status VARCHAR(20) DEFAULT 'NONE' COMMENT '退款状态 NONE-无退款 APPLYING-退款申请中 APPROVED-退款已同意 REJECTED-退款已拒绝',
    paid_amount DECIMAL(10, 2) DEFAULT NULL COMMENT '付款金额',
    paid_time DATETIME DEFAULT NULL COMMENT '付款时间',
    refund_amount DECIMAL(10, 2) DEFAULT NULL COMMENT '退款金额',
    refund_time DATETIME DEFAULT NULL COMMENT '退款时间',
    rejected_by BIGINT DEFAULT NULL COMMENT '拒绝订单的用户ID',
    rejected_at DATETIME DEFAULT NULL COMMENT '拒绝订单时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_buyer_id (buyer_id),
    INDEX idx_seller_id (seller_id),
    INDEX idx_product_id (product_id),
    INDEX idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

CREATE TABLE IF NOT EXISTS chat_room (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '聊天室ID',
    product_id BIGINT COMMENT '商品ID',
    request_id BIGINT COMMENT '求购ID',
    user1_id BIGINT NOT NULL COMMENT '用户1ID',
    user2_id BIGINT NOT NULL COMMENT '用户2ID',
    last_message TEXT COMMENT '最后一条消息',
    last_message_time DATETIME COMMENT '最后消息时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_user1 (user1_id),
    INDEX idx_user2 (user2_id),
    INDEX idx_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天室表';

CREATE TABLE IF NOT EXISTS message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    room_id BIGINT NOT NULL COMMENT '聊天室ID',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    content TEXT NOT NULL COMMENT '消息内容',
    type VARCHAR(20) DEFAULT 'TEXT' COMMENT '消息类型 TEXT-文本 IMAGE-图片',
    read_status TINYINT DEFAULT 0 COMMENT '已读状态 0-未读 1-已读',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_room_id (room_id),
    INDEX idx_sender_id (sender_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

CREATE TABLE IF NOT EXISTS comment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
    user_id BIGINT NOT NULL COMMENT '评论用户ID',
    product_id BIGINT COMMENT '商品ID',
    request_id BIGINT COMMENT '求购ID',
    content TEXT NOT NULL COMMENT '评论内容',
    parent_id BIGINT COMMENT '父评论ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_user_id (user_id),
    INDEX idx_product_id (product_id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

CREATE TABLE IF NOT EXISTS review (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    reviewer_id BIGINT NOT NULL COMMENT '评价人ID',
    reviewee_id BIGINT NOT NULL COMMENT '被评价人ID',
    rating INT NOT NULL COMMENT '评分 1-5',
    content TEXT COMMENT '评价内容',
    tags VARCHAR(255) COMMENT '标签 JSON格式',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_order_id (order_id),
    INDEX idx_reviewer_id (reviewer_id),
    INDEX idx_reviewee_id (reviewee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

CREATE TABLE IF NOT EXISTS user_want (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_product (user_id, product_id),
    INDEX idx_user_id (user_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户想要表';

CREATE TABLE IF NOT EXISTS report (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '举报ID',
    reporter_id BIGINT NOT NULL COMMENT '举报人ID',
    reported_user_id BIGINT COMMENT '被举报用户ID',
    reported_product_id BIGINT COMMENT '被举报商品ID',
    reported_request_id BIGINT COMMENT '被举报求购ID',
    order_id BIGINT COMMENT '关联订单ID',
    reason VARCHAR(255) NOT NULL COMMENT '举报原因',
    description TEXT COMMENT '详细描述',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态 PENDING-待处理 PROCESSING-处理中 RESOLVED-已解决 REJECTED-已拒绝',
    handler_id BIGINT COMMENT '处理人ID',
    handle_result TEXT COMMENT '处理结果',
    appeal_level INT DEFAULT 1 COMMENT '投诉层级 1-首次投诉 2-二次投诉',
    parent_report_id BIGINT COMMENT '父投诉ID',
    decision_source VARCHAR(20) DEFAULT 'AI' COMMENT '处理来源 AI/ADMIN',
    ai_decision_reason TEXT COMMENT 'AI处理理由',
    finalized TINYINT(1) DEFAULT 0 COMMENT '是否终局',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_reporter_id (reporter_id),
    INDEX idx_reported_user (reported_user_id),
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报表';

CREATE TABLE IF NOT EXISTS announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT NOT NULL COMMENT '内容',
    type VARCHAR(20) DEFAULT 'NOTICE' COMMENT '类型 NOTICE-公告 WARNING-警告',
    status TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

CREATE TABLE IF NOT EXISTS verification_code (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    code VARCHAR(10) NOT NULL COMMENT '验证码',
    type VARCHAR(20) NOT NULL COMMENT '类型 REGISTER-注册 LOGIN-登录 RESET-重置密码 VERIFY-认证',
    expired_at DATETIME NOT NULL COMMENT '过期时间',
    used TINYINT DEFAULT 0 COMMENT '是否已使用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_phone (phone),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='验证码表';

-- ==================== 基础种子数据（可重复执行） ====================
-- 管理员账号：admin / Admin123
INSERT INTO user (
    username, password, nickname, avatar, phone, email,
    student_id, school, campus, dormitory,
    verified, credit_score, role, status
) VALUES (
    'admin',
    '$2a$10$KduNObyuh7QOXqwYwf3ZieDXwItD9lH.MCFBbC.Ys0ERL7zxwnFsO',
    '平台管理员',
    NULL,
    '13800000000',
    'admin@campustrade.local',
    'A0001',
    '校园二手交易平台',
    '主校区',
    '运营中心',
    1,
    100,
    'ADMIN',
    1
)
ON DUPLICATE KEY UPDATE
    password = VALUES(password),
    nickname = VALUES(nickname),
    role = VALUES(role),
    status = VALUES(status),
    verified = VALUES(verified),
    credit_score = VALUES(credit_score);

-- 普通卖家/买家账号（便于演示）
INSERT INTO user (
    username, password, nickname, avatar, phone, email,
    student_id, school, campus, dormitory,
    verified, credit_score, role, status
) VALUES (
    'seller_amy',
    '$2a$10$As9.jix21OZXOvCbKX18nemWrcJew6RWk6GiX2..kyXJxUXquxkfu',
    '学姐Amy',
    NULL,
    '13800000001',
    'amy@campustrade.local',
    'S2024001',
    '校园二手交易平台',
    '东校区',
    '3号宿舍楼',
    1,
    98,
    'USER',
    1
),
(
    'buyer_mike',
    '$2a$10$l8AyzIkTVSHDUosxCp4sEeqBCiYVSyDYDJtoHbNb9qH3CHoskKHqi',
    '同学Mike',
    NULL,
    '13800000002',
    'mike@campustrade.local',
    'S2024002',
    '校园二手交易平台',
    '西校区',
    '6号宿舍楼',
    1,
    96,
    'USER',
    1
)
ON DUPLICATE KEY UPDATE
    password = VALUES(password),
    nickname = VALUES(nickname),
    role = VALUES(role),
    status = VALUES(status),
    verified = VALUES(verified),
    credit_score = VALUES(credit_score);

-- 基础商品（避免首页空数据）
INSERT INTO product (
    user_id, title, description, price, original_price, category,
    condition_level, images, trade_location, latitude, longitude,
    view_count, want_count, status
)
SELECT
    u.id,
    '99新 iPad 9 64G WiFi版',
    '课程记笔记和平板追剧都很丝滑，电池健康优秀，附保护壳和原装充电器。',
    1588.00,
    2599.00,
    '数码产品',
    '几乎全新',
    '["https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?auto=format&fit=crop&w=1000&q=80"]',
    '图书馆北门',
    NULL,
    NULL,
    126,
    32,
    'ON_SALE'
FROM user u
WHERE u.username = 'seller_amy'
  AND NOT EXISTS (
      SELECT 1 FROM product p WHERE p.title = '99新 iPad 9 64G WiFi版' AND p.deleted = 0
  );

INSERT INTO product (
    user_id, title, description, price, original_price, category,
    condition_level, images, trade_location, latitude, longitude,
    view_count, want_count, status
)
SELECT
    u.id,
    '机械键盘 红轴 87键',
    '宿舍安静使用，键帽干净，支持热插拔，带原装数据线。',
    189.00,
    399.00,
    '数码产品',
    '轻微使用痕迹',
    '["https://images.unsplash.com/photo-1511467687858-23d96c32e4ae?auto=format&fit=crop&w=1000&q=80"]',
    '一食堂门口',
    NULL,
    NULL,
    88,
    24,
    'ON_SALE'
FROM user u
WHERE u.username = 'seller_amy'
  AND NOT EXISTS (
      SELECT 1 FROM product p WHERE p.title = '机械键盘 红轴 87键' AND p.deleted = 0
  );

INSERT INTO product (
    user_id, title, description, price, original_price, category,
    condition_level, images, trade_location, latitude, longitude,
    view_count, want_count, status
)
SELECT
    u.id,
    '高等数学同济版（上下册）',
    '笔记清晰无缺页，适合理工科新生复习，打包优先。',
    58.00,
    128.00,
    '图书教材',
    '轻微使用痕迹',
    '["https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=1000&q=80"]',
    '教学楼A区',
    NULL,
    NULL,
    67,
    19,
    'ON_SALE'
FROM user u
WHERE u.username = 'seller_amy'
  AND NOT EXISTS (
      SELECT 1 FROM product p WHERE p.title = '高等数学同济版（上下册）' AND p.deleted = 0
  );

INSERT INTO product (
    user_id, title, description, price, original_price, category,
    condition_level, images, trade_location, latitude, longitude,
    view_count, want_count, status
)
SELECT
    u.id,
    '小米空气炸锅 3.5L',
    '毕业转手，功能正常，烤鸡翅和薯条都很好用。',
    139.00,
    299.00,
    '生活用品',
    '几乎全新',
    '["https://images.unsplash.com/photo-1622037022824-0c71d2f5febb?auto=format&fit=crop&w=1000&q=80"]',
    '南门快递站',
    NULL,
    NULL,
    73,
    21,
    'ON_SALE'
FROM user u
WHERE u.username = 'buyer_mike'
  AND NOT EXISTS (
      SELECT 1 FROM product p WHERE p.title = '小米空气炸锅 3.5L' AND p.deleted = 0
  );

INSERT INTO product (
    user_id, title, description, price, original_price, category,
    condition_level, images, trade_location, latitude, longitude,
    view_count, want_count, status
)
SELECT
    u.id,
    'Nike 运动外套 M码',
    '换季清衣柜，版型很好看，适合春秋跑步和通勤。',
    129.00,
    499.00,
    '服装配饰',
    '轻微使用痕迹',
    '["https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=1000&q=80"]',
    '体育馆东门',
    NULL,
    NULL,
    91,
    27,
    'ON_SALE'
FROM user u
WHERE u.username = 'buyer_mike'
  AND NOT EXISTS (
      SELECT 1 FROM product p WHERE p.title = 'Nike 运动外套 M码' AND p.deleted = 0
  );

INSERT INTO product (
    user_id, title, description, price, original_price, category,
    condition_level, images, trade_location, latitude, longitude,
    view_count, want_count, status
)
SELECT
    u.id,
    '迪卡侬瑜伽垫 + 弹力带',
    '宿舍健身党必备，厚度适中，无明显磨损。',
    45.00,
    109.00,
    '运动户外',
    '轻微使用痕迹',
    '["https://images.unsplash.com/photo-1599058917212-d750089bc07e?auto=format&fit=crop&w=1000&q=80"]',
    '操场看台',
    NULL,
    NULL,
    52,
    16,
    'ON_SALE'
FROM user u
WHERE u.username = 'seller_amy'
  AND NOT EXISTS (
      SELECT 1 FROM product p WHERE p.title = '迪卡侬瑜伽垫 + 弹力带' AND p.deleted = 0
  );

INSERT INTO product (
    user_id, title, description, price, original_price, category,
    condition_level, images, trade_location, latitude, longitude,
    view_count, want_count, status
)
SELECT
    u.id,
    '宿舍落地台灯 护眼款',
    '三档调光，晚上写作业很舒服，灯杆可折叠。',
    36.00,
    89.00,
    '生活用品',
    '几乎全新',
    '["https://images.unsplash.com/photo-1507473885765-e6ed057f782c?auto=format&fit=crop&w=1000&q=80"]',
    '二号教学楼大厅',
    NULL,
    NULL,
    49,
    14,
    'ON_SALE'
FROM user u
WHERE u.username = 'buyer_mike'
  AND NOT EXISTS (
      SELECT 1 FROM product p WHERE p.title = '宿舍落地台灯 护眼款' AND p.deleted = 0
  );

INSERT INTO product (
    user_id, title, description, price, original_price, category,
    condition_level, images, trade_location, latitude, longitude,
    view_count, want_count, status
)
SELECT
    u.id,
    '罗技无线鼠标 M330',
    '静音按键，续航稳定，办公和上课都够用。',
    69.00,
    149.00,
    '数码产品',
    '轻微使用痕迹',
    '["https://images.unsplash.com/photo-1527814050087-3793815479db?auto=format&fit=crop&w=1000&q=80"]',
    '创新创业中心门口',
    NULL,
    NULL,
    62,
    18,
    'ON_SALE'
FROM user u
WHERE u.username = 'seller_amy'
  AND NOT EXISTS (
      SELECT 1 FROM product p WHERE p.title = '罗技无线鼠标 M330' AND p.deleted = 0
  );

-- ==================== 场景化测试数据（可重复执行） ====================
-- 说明：用于模拟日常使用链路。商品/求购各补充100条，其余业务表补充约10条。

-- 扩展演示用户（密码哈希与 admin 一致，可用同一演示密码）
INSERT INTO user (
    username, password, nickname, avatar, phone, email,
    student_id, school, campus, dormitory,
    verified, credit_score, role, status
)
WITH RECURSIVE seq_user AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq_user WHERE n < 12
)
SELECT
    CONCAT('demo_u', LPAD(s.n, 2, '0')),
    '$2a$10$KduNObyuh7QOXqwYwf3ZieDXwItD9lH.MCFBbC.Ys0ERL7zxwnFsO',
    CONCAT('演示用户', LPAD(s.n, 2, '0')),
    NULL,
    CONCAT('1390000', LPAD(s.n, 4, '0')),
    CONCAT('demo_u', LPAD(s.n, 2, '0'), '@campustrade.local'),
    CONCAT('D2026', LPAD(s.n, 4, '0')),
    '校园二手交易平台',
    ELT(((s.n - 1) % 3) + 1, '东校区', '西校区', '南校区'),
    CONCAT(((s.n - 1) % 10) + 1, '号宿舍楼'),
    IF(MOD(s.n, 4) = 0, 0, 1),
    85 + (s.n % 16),
    'USER',
    1
FROM seq_user s
ON DUPLICATE KEY UPDATE
    nickname = VALUES(nickname),
    phone = VALUES(phone),
    email = VALUES(email),
    student_id = VALUES(student_id),
    school = VALUES(school),
    campus = VALUES(campus),
    dormitory = VALUES(dormitory),
    verified = VALUES(verified),
    credit_score = VALUES(credit_score),
    role = VALUES(role),
    status = VALUES(status);

-- 商品发布测试数据：100条
INSERT INTO product (
    user_id, title, description, price, original_price, category,
    condition_level, images, trade_location, latitude, longitude,
    view_count, want_count, status, create_time, update_time
)
WITH RECURSIVE seq_product AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq_product WHERE n < 100
)
SELECT
    u.id,
    CONCAT('测试商品-', LPAD(s.n, 3, '0')),
    CONCAT('模拟日常发布场景：第', LPAD(s.n, 3, '0'), '号商品，支持当面验货，功能正常。'),
    ROUND(29 + s.n * 6.8, 2),
    ROUND(49 + s.n * 8.5, 2),
    ELT(((s.n - 1) % 6) + 1, '数码产品', '图书教材', '生活用品', '服装配饰', '运动户外', '其他'),
    ELT(((s.n - 1) % 4) + 1, '全新', '几乎全新', '轻微使用痕迹', '明显使用痕迹'),
    JSON_ARRAY(CONCAT('https://picsum.photos/seed/campus-product-', LPAD(s.n, 3, '0'), '/800/600')),
    ELT(((s.n - 1) % 8) + 1, '图书馆南门', '一食堂门口', '二食堂门口', '体育馆东门', '实验楼大厅', '教学楼A区', '创业中心门口', '南门快递站'),
    NULL,
    NULL,
    40 + s.n * 3,
    MOD(s.n * 7, 66),
    CASE
        WHEN MOD(s.n, 20) = 0 THEN 'OFF_SHELF'
        WHEN MOD(s.n, 9) = 0 THEN 'SOLD'
        ELSE 'ON_SALE'
    END,
    DATE_SUB(NOW(), INTERVAL (240 - s.n) HOUR),
    DATE_SUB(NOW(), INTERVAL (120 - s.n) HOUR)
FROM seq_product s
JOIN user u ON u.username = CONCAT('demo_u', LPAD(((s.n - 1) % 12) + 1, 2, '0'))
WHERE NOT EXISTS (
    SELECT 1
    FROM product p
    WHERE p.title = CONCAT('测试商品-', LPAD(s.n, 3, '0'))
      AND p.deleted = 0
);

-- 求购发布测试数据：100条
INSERT INTO purchase_request (
    user_id, title, description, budget_min, budget_max, category,
    images, trade_location, latitude, longitude,
    view_count, status, create_time, update_time
)
WITH RECURSIVE seq_request AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq_request WHERE n < 100
)
SELECT
    u.id,
    CONCAT('测试求购-', LPAD(s.n, 3, '0')),
    CONCAT('模拟日常求购场景：希望尽快收第', LPAD(s.n, 3, '0'), '号需求对应商品，支持校内面交。'),
    ROUND(15 + s.n * 4.3, 2),
    ROUND(55 + s.n * 5.8, 2),
    ELT(((s.n - 1) % 6) + 1, '数码产品', '图书教材', '生活用品', '服装配饰', '运动户外', '其他'),
    JSON_ARRAY(CONCAT('https://picsum.photos/seed/campus-request-', LPAD(s.n, 3, '0'), '/800/600')),
    ELT(((s.n - 1) % 8) + 1, '图书馆北门', '一食堂门口', '二食堂门口', '操场看台', '教学楼B区', '实验楼东门', '西门公交站', '南门快递站'),
    NULL,
    NULL,
    20 + s.n * 2,
    CASE
        WHEN MOD(s.n, 11) = 0 THEN 'CLOSED'
        ELSE 'ACTIVE'
    END,
    DATE_SUB(NOW(), INTERVAL (220 - s.n) HOUR),
    DATE_SUB(NOW(), INTERVAL (110 - s.n) HOUR)
FROM seq_request s
JOIN user u ON u.username = CONCAT('demo_u', LPAD(((s.n + 5) % 12) + 1, 2, '0'))
WHERE NOT EXISTS (
    SELECT 1
    FROM purchase_request r
    WHERE r.title = CONCAT('测试求购-', LPAD(s.n, 3, '0'))
      AND r.deleted = 0
);

-- 订单测试数据：10条（混合商品成交与求购撮合场景）
INSERT INTO orders (
    order_no, buyer_id, seller_id, product_id, request_id,
    product_title, price, trade_location, trade_time,
    status, buyer_confirmed, seller_confirmed, create_time, update_time
)
WITH RECURSIVE seq_order AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq_order WHERE n < 10
)
SELECT
    CONCAT('ORDTEST20260414', LPAD(s.n, 2, '0')),
    buyer.id,
    seller.id,
    p.id,
    r.id,
    p.title,
    ROUND((p.price + IFNULL(r.budget_max, p.price)) / 2, 2),
    ELT(((s.n - 1) % 6) + 1, '图书馆门口', '一食堂门口', '体育馆东门', '教学楼A区', '实验楼大厅', '创业中心门口'),
    DATE_ADD(NOW(), INTERVAL s.n DAY),
    CASE
        WHEN s.n <= 3 THEN 'PENDING'
        WHEN s.n <= 6 THEN 'CONFIRMED'
        WHEN s.n <= 8 THEN 'COMPLETED'
        ELSE 'CANCELLED'
    END,
    IF(s.n IN (4, 5, 7, 8), 1, 0),
    IF(s.n IN (4, 6, 7, 8), 1, 0),
    DATE_SUB(NOW(), INTERVAL (20 - s.n) DAY),
    DATE_SUB(NOW(), INTERVAL (10 - s.n) DAY)
FROM seq_order s
JOIN user buyer ON buyer.username = CONCAT('demo_u', LPAD(((s.n - 1) % 12) + 1, 2, '0'))
JOIN user seller ON seller.username = CONCAT('demo_u', LPAD(((s.n + 5) % 12) + 1, 2, '0'))
JOIN product p ON p.title = CONCAT('测试商品-', LPAD(s.n, 3, '0'))
JOIN purchase_request r ON r.title = CONCAT('测试求购-', LPAD(s.n, 3, '0'))
WHERE NOT EXISTS (
    SELECT 1 FROM orders o WHERE o.order_no = CONCAT('ORDTEST20260414', LPAD(s.n, 2, '0'))
);

-- 聊天室测试数据：10条
INSERT INTO chat_room (
    product_id, request_id, user1_id, user2_id,
    last_message, last_message_time, create_time, update_time
)
WITH RECURSIVE seq_room AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq_room WHERE n < 10
)
SELECT
    o.product_id,
    o.request_id,
    o.buyer_id,
    o.seller_id,
    CONCAT('关于订单 ', o.order_no, ' 的沟通中'),
    DATE_SUB(NOW(), INTERVAL s.n HOUR),
    DATE_SUB(NOW(), INTERVAL (3 + s.n) DAY),
    DATE_SUB(NOW(), INTERVAL s.n HOUR)
FROM seq_room s
JOIN orders o ON o.order_no = CONCAT('ORDTEST20260414', LPAD(s.n, 2, '0'))
WHERE NOT EXISTS (
    SELECT 1
    FROM chat_room c
    WHERE c.product_id = o.product_id
      AND c.user1_id = o.buyer_id
      AND c.user2_id = o.seller_id
      AND c.deleted = 0
);

-- 消息测试数据：10条
INSERT INTO message (
    room_id, sender_id, content, type, read_status, create_time
)
WITH RECURSIVE seq_msg AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq_msg WHERE n < 10
)
SELECT
    c.id,
    CASE WHEN MOD(s.n, 2) = 1 THEN c.user1_id ELSE c.user2_id END,
    CONCAT('测试对话消息-', LPAD(s.n, 2, '0'), '：这件商品还在吗？可以今天面交。'),
    CASE WHEN MOD(s.n, 5) = 0 THEN 'IMAGE' ELSE 'TEXT' END,
    IF(MOD(s.n, 3) = 0, 1, 0),
    DATE_SUB(NOW(), INTERVAL s.n HOUR)
FROM seq_msg s
JOIN orders o ON o.order_no = CONCAT('ORDTEST20260414', LPAD(s.n, 2, '0'))
JOIN chat_room c
  ON c.product_id = o.product_id
 AND c.user1_id = o.buyer_id
 AND c.user2_id = o.seller_id
WHERE NOT EXISTS (
    SELECT 1
    FROM message m
    WHERE m.room_id = c.id
      AND m.content = CONCAT('测试对话消息-', LPAD(s.n, 2, '0'), '：这件商品还在吗？可以今天面交。')
      AND m.deleted = 0
);

-- 评论测试数据：6条主评论 + 4条回复
INSERT INTO comment (
    user_id, product_id, request_id, content, create_time, update_time
)
WITH RECURSIVE seq_comment_main AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq_comment_main WHERE n < 6
)
SELECT
    u.id,
    CASE WHEN s.n <= 3 THEN p.id ELSE NULL END,
    CASE WHEN s.n > 3 THEN r.id ELSE NULL END,
    CONCAT('测试评论主贴-', LPAD(s.n, 2, '0'), '：支持当面验货吗？'),
    DATE_SUB(NOW(), INTERVAL s.n DAY),
    DATE_SUB(NOW(), INTERVAL s.n DAY)
FROM seq_comment_main s
JOIN user u ON u.username = CONCAT('demo_u', LPAD(((s.n + 1) % 12) + 1, 2, '0'))
LEFT JOIN product p ON p.title = CONCAT('测试商品-', LPAD(s.n, 3, '0'))
LEFT JOIN purchase_request r ON r.title = CONCAT('测试求购-', LPAD((s.n + 10), 3, '0'))
WHERE NOT EXISTS (
    SELECT 1 FROM comment c WHERE c.content = CONCAT('测试评论主贴-', LPAD(s.n, 2, '0'), '：支持当面验货吗？') AND c.deleted = 0
);

INSERT INTO comment (
    user_id, product_id, request_id, content, parent_id, create_time, update_time
)
WITH RECURSIVE seq_comment_reply AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq_comment_reply WHERE n < 4
)
SELECT
    u.id,
    parent.product_id,
    parent.request_id,
    CONCAT('测试评论回复-', LPAD(s.n, 2, '0'), '：可以的，今晚七点后都方便。'),
    parent.id,
    DATE_SUB(NOW(), INTERVAL (s.n - 1) DAY),
    DATE_SUB(NOW(), INTERVAL (s.n - 1) DAY)
FROM seq_comment_reply s
JOIN comment parent
  ON parent.content = CONCAT('测试评论主贴-', LPAD(s.n, 2, '0'), '：支持当面验货吗？')
 AND parent.deleted = 0
JOIN user u ON u.username = CONCAT('demo_u', LPAD(((s.n + 7) % 12) + 1, 2, '0'))
WHERE NOT EXISTS (
    SELECT 1 FROM comment c WHERE c.content = CONCAT('测试评论回复-', LPAD(s.n, 2, '0'), '：可以的，今晚七点后都方便。') AND c.deleted = 0
);

-- 评价测试数据：10条
INSERT INTO review (
    order_id, reviewer_id, reviewee_id, rating, content, tags, create_time, update_time
)
WITH RECURSIVE seq_review AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq_review WHERE n < 10
)
SELECT
    o.id,
    CASE WHEN MOD(s.n, 2) = 1 THEN o.buyer_id ELSE o.seller_id END,
    CASE WHEN MOD(s.n, 2) = 1 THEN o.seller_id ELSE o.buyer_id END,
    3 + (s.n % 3),
    CONCAT('测试评价-', LPAD(s.n, 2, '0'), '：沟通顺畅，交易体验良好。'),
    JSON_ARRAY(
        ELT(((s.n - 1) % 4) + 1, '回复快', '描述一致', '守时', '好沟通'),
        ELT(((s.n + 1) % 4) + 1, '态度好', '价格合理', '物品干净', '推荐')
    ),
    DATE_SUB(NOW(), INTERVAL (15 - s.n) DAY),
    DATE_SUB(NOW(), INTERVAL (15 - s.n) DAY)
FROM seq_review s
JOIN orders o ON o.order_no = CONCAT('ORDTEST20260414', LPAD(s.n, 2, '0'))
WHERE NOT EXISTS (
    SELECT 1
    FROM review rv
    WHERE rv.order_id = o.id
      AND rv.reviewer_id = CASE WHEN MOD(s.n, 2) = 1 THEN o.buyer_id ELSE o.seller_id END
      AND rv.deleted = 0
);

-- 想要/收藏测试数据：10条
INSERT INTO user_want (
    user_id, product_id, create_time
)
WITH RECURSIVE seq_want AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq_want WHERE n < 10
)
SELECT
    u.id,
    p.id,
    DATE_SUB(NOW(), INTERVAL s.n DAY)
FROM seq_want s
JOIN user u ON u.username = CONCAT('demo_u', LPAD(((s.n + 2) % 12) + 1, 2, '0'))
JOIN product p ON p.title = CONCAT('测试商品-', LPAD((s.n + 20), 3, '0'))
WHERE NOT EXISTS (
    SELECT 1
    FROM user_want uw
    WHERE uw.user_id = u.id
      AND uw.product_id = p.id
);

-- 举报测试数据：10条
INSERT INTO report (
    reporter_id, reported_user_id, reported_product_id, reported_request_id, order_id,
    reason, description, status, handler_id, handle_result,
    create_time, update_time
)
WITH RECURSIVE seq_report AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq_report WHERE n < 10
)
SELECT
    reporter.id,
    CASE WHEN MOD(s.n, 3) = 1 THEN target_user.id ELSE NULL END,
    CASE WHEN MOD(s.n, 3) = 2 THEN p.id ELSE NULL END,
    CASE WHEN MOD(s.n, 3) = 0 THEN r.id ELSE NULL END,
    o.id,
    CONCAT('测试举报-', LPAD(s.n, 2, '0')),
    CONCAT('模拟举报场景：第', LPAD(s.n, 2, '0'), '条，需人工复核。'),
    CASE
        WHEN s.n <= 3 THEN 'PENDING'
        WHEN s.n <= 6 THEN 'PROCESSING'
        WHEN s.n <= 8 THEN 'RESOLVED'
        ELSE 'REJECTED'
    END,
    CASE WHEN s.n <= 3 THEN NULL ELSE admin_user.id END,
    CASE
        WHEN s.n <= 3 THEN NULL
        WHEN s.n <= 6 THEN '已受理，等待补充凭证'
        WHEN s.n <= 8 THEN '核实成立，已处理'
        ELSE '证据不足，驳回举报'
    END,
    DATE_SUB(NOW(), INTERVAL (12 - s.n) DAY),
    DATE_SUB(NOW(), INTERVAL (11 - s.n) DAY)
FROM seq_report s
JOIN user reporter ON reporter.username = CONCAT('demo_u', LPAD(((s.n + 3) % 12) + 1, 2, '0'))
JOIN user target_user ON target_user.username = CONCAT('demo_u', LPAD(((s.n + 8) % 12) + 1, 2, '0'))
JOIN product p ON p.title = CONCAT('测试商品-', LPAD((s.n + 30), 3, '0'))
JOIN purchase_request r ON r.title = CONCAT('测试求购-', LPAD((s.n + 30), 3, '0'))
JOIN orders o ON o.order_no = CONCAT('ORDTEST20260414', LPAD(s.n, 2, '0'))
JOIN user admin_user ON admin_user.username = 'admin'
WHERE NOT EXISTS (
    SELECT 1 FROM report rp WHERE rp.reason = CONCAT('测试举报-', LPAD(s.n, 2, '0')) AND rp.deleted = 0
);

-- 公告测试数据：10条
INSERT INTO announcement (
    title, content, type, status, create_time, update_time
)
WITH RECURSIVE seq_notice AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq_notice WHERE n < 10
)
SELECT
    CONCAT('平台测试公告-', LPAD(s.n, 2, '0')),
    CONCAT('这是第', LPAD(s.n, 2, '0'), '条模拟公告，用于展示首页公告流与后台管理能力。'),
    CASE WHEN MOD(s.n, 4) = 0 THEN 'WARNING' ELSE 'NOTICE' END,
    IF(s.n = 10, 0, 1),
    DATE_SUB(NOW(), INTERVAL (20 - s.n) DAY),
    DATE_SUB(NOW(), INTERVAL (20 - s.n) DAY)
FROM seq_notice s
WHERE NOT EXISTS (
    SELECT 1 FROM announcement a WHERE a.title = CONCAT('平台测试公告-', LPAD(s.n, 2, '0')) AND a.deleted = 0
);

-- 验证码测试数据：10条
INSERT INTO verification_code (
    phone, email, code, type, expired_at, used, create_time
)
WITH RECURSIVE seq_code AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq_code WHERE n < 10
)
SELECT
    CONCAT('1371000', LPAD(s.n, 4, '0')),
    CONCAT('verify_user_', LPAD(s.n, 2, '0'), '@campustrade.local'),
    LPAD(120000 + s.n, 6, '0'),
    ELT(((s.n - 1) % 4) + 1, 'REGISTER', 'LOGIN', 'RESET', 'VERIFY'),
    DATE_ADD(NOW(), INTERVAL 30 MINUTE),
    IF(MOD(s.n, 4) = 0, 1, 0),
    DATE_SUB(NOW(), INTERVAL s.n MINUTE)
FROM seq_code s
WHERE NOT EXISTS (
    SELECT 1
    FROM verification_code v
    WHERE v.email = CONCAT('verify_user_', LPAD(s.n, 2, '0'), '@campustrade.local')
      AND v.code = LPAD(120000 + s.n, 6, '0')
      AND v.type = ELT(((s.n - 1) % 4) + 1, 'REGISTER', 'LOGIN', 'RESET', 'VERIFY')
);
