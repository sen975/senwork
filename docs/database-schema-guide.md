# 校园二手交易平台数据库设计说明

> 文件来源：`campus-trade-backend/src/main/resources/schema.sql`
> 适用数据库：MySQL 8.x（`utf8mb4` / `utf8mb4_unicode_ci`）

## 1. 数据库级定义

- 数据库名：`campus_trade`
- 字符集：`utf8mb4`
- 排序规则：`utf8mb4_unicode_ci`
- 存储引擎：所有表均为 `InnoDB`
- 主键策略：所有业务表使用 `BIGINT AUTO_INCREMENT` 主键
- 删除策略：多数表使用 `deleted TINYINT DEFAULT 0` 软删除标记
- 时间字段：普遍采用
  - `create_time DATETIME DEFAULT CURRENT_TIMESTAMP`
  - `update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP`（部分表没有 `update_time`）
- 外键策略：当前 schema **未显式声明 FOREIGN KEY**，通过 `*_id` 进行逻辑关联

---

## 2. 表结构说明

## 2.1 `user`（用户表）

### 表用途
存储平台用户账号信息、认证信息、角色和状态。

### 字段定义
| 字段 | 类型 | 必填 | 默认值 | 含义 | 定义规则 |
|---|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 用户ID | 主键，自增 |
| username | VARCHAR(50) | 是 | 无 | 用户名 | 唯一（UNIQUE），用于登录 |
| password | VARCHAR(255) | 是 | 无 | 密码 | 存储加密后的密码（如 BCrypt） |
| nickname | VARCHAR(50) | 否 | NULL | 昵称 | 展示名称 |
| avatar | VARCHAR(255) | 否 | NULL | 头像 | 头像URL |
| phone | VARCHAR(20) | 否 | NULL | 手机号 | 有普通索引 |
| email | VARCHAR(100) | 否 | NULL | 邮箱 | 可用于通知/找回 |
| student_id | VARCHAR(50) | 否 | NULL | 学号 | 有普通索引 |
| school | VARCHAR(100) | 否 | NULL | 学校 | 校园认证信息 |
| campus | VARCHAR(100) | 否 | NULL | 校区 | 校园认证信息 |
| dormitory | VARCHAR(100) | 否 | NULL | 宿舍楼 | 线下交易参考 |
| verified | TINYINT | 否 | 0 | 是否认证 | 0=未认证，1=已认证 |
| credit_score | INT | 否 | 100 | 信用分 | 默认100 |
| role | VARCHAR(20) | 否 | USER | 角色 | USER=普通用户，ADMIN=管理员 |
| status | TINYINT | 否 | 1 | 用户状态 | 0=禁用，1=正常 |
| create_time | DATETIME | 否 | 当前时间 | 创建时间 | 自动写入 |
| update_time | DATETIME | 否 | 当前时间 | 更新时间 | 自动更新 |
| deleted | TINYINT | 否 | 0 | 删除标记 | 0=未删除，1=已删除 |

### 索引/约束
- 主键：`PRIMARY KEY (id)`
- 唯一键：`UNIQUE (username)`
- 普通索引：`idx_username(username)`, `idx_phone(phone)`, `idx_student_id(student_id)`

---

## 2.2 `product`（商品表）

### 表用途
存储用户发布的二手商品信息。

### 字段定义
| 字段 | 类型 | 必填 | 默认值 | 含义 | 定义规则 |
|---|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 商品ID | 主键，自增 |
| user_id | BIGINT | 是 | 无 | 发布者ID | 逻辑关联 `user.id` |
| title | VARCHAR(200) | 是 | 无 | 商品标题 | 必填 |
| description | TEXT | 否 | NULL | 商品描述 | 长文本 |
| price | DECIMAL(10,2) | 是 | 无 | 售价 | 必填，金额两位小数 |
| original_price | DECIMAL(10,2) | 否 | NULL | 原价 | 可选 |
| category | VARCHAR(50) | 否 | NULL | 分类 | 如数码/图书等 |
| condition_level | VARCHAR(20) | 否 | NULL | 新旧程度 | 全新/几乎全新/轻微使用痕迹/明显使用痕迹 |
| images | TEXT | 否 | NULL | 图片列表 | JSON 字符串（URL数组） |
| trade_location | VARCHAR(200) | 否 | NULL | 交易地点 | 线下交易地点 |
| latitude | DECIMAL(10,6) | 否 | NULL | 纬度 | 地理位置 |
| longitude | DECIMAL(10,6) | 否 | NULL | 经度 | 地理位置 |
| view_count | INT | 否 | 0 | 浏览次数 | 统计字段 |
| want_count | INT | 否 | 0 | 想要次数 | 统计字段 |
| status | VARCHAR(20) | 否 | ON_SALE | 状态 | ON_SALE=在售，SOLD=已售，OFF_SHELF=下架 |
| create_time | DATETIME | 否 | 当前时间 | 创建时间 | 自动写入 |
| update_time | DATETIME | 否 | 当前时间 | 更新时间 | 自动更新 |
| deleted | TINYINT | 否 | 0 | 删除标记 | 软删除 |

### 索引
- `idx_user_id(user_id)`
- `idx_category(category)`
- `idx_status(status)`
- `idx_create_time(create_time)`

---

## 2.3 `purchase_request`（求购表）

### 表用途
存储用户发布的求购需求。

### 字段定义
| 字段 | 类型 | 必填 | 默认值 | 含义 | 定义规则 |
|---|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 求购ID | 主键 |
| user_id | BIGINT | 是 | 无 | 发布用户ID | 逻辑关联用户 |
| title | VARCHAR(200) | 是 | 无 | 求购标题 | 必填 |
| description | TEXT | 否 | NULL | 求购描述 | 长文本 |
| budget_min | DECIMAL(10,2) | 否 | NULL | 预算下限 | 金额 |
| budget_max | DECIMAL(10,2) | 否 | NULL | 预算上限 | 金额 |
| category | VARCHAR(50) | 否 | NULL | 分类 | 可用于筛选 |
| images | TEXT | 否 | NULL | 参考图片 | JSON 字符串 |
| trade_location | VARCHAR(200) | 否 | NULL | 期望交易地点 | 文本位置 |
| latitude | DECIMAL(10,6) | 否 | NULL | 纬度 | 地理位置 |
| longitude | DECIMAL(10,6) | 否 | NULL | 经度 | 地理位置 |
| view_count | INT | 否 | 0 | 浏览次数 | 统计字段 |
| status | VARCHAR(20) | 否 | ACTIVE | 状态 | ACTIVE=进行中，CLOSED=已关闭 |
| create_time | DATETIME | 否 | 当前时间 | 创建时间 | 自动写入 |
| update_time | DATETIME | 否 | 当前时间 | 更新时间 | 自动更新 |
| deleted | TINYINT | 否 | 0 | 删除标记 | 软删除 |

### 索引
- `idx_user_id(user_id)`
- `idx_category(category)`
- `idx_status(status)`

---

## 2.4 `orders`（订单表）

### 表用途
存储商品/求购撮合后的交易订单。

### 字段定义
| 字段 | 类型 | 必填 | 默认值 | 含义 | 定义规则 |
|---|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 订单ID | 主键 |
| order_no | VARCHAR(50) | 是 | 无 | 订单号 | 唯一（UNIQUE） |
| buyer_id | BIGINT | 是 | 无 | 买家ID | 逻辑关联用户 |
| seller_id | BIGINT | 是 | 无 | 卖家ID | 逻辑关联用户 |
| product_id | BIGINT | 否 | NULL | 商品ID | 来自商品成交可用 |
| request_id | BIGINT | 否 | NULL | 求购ID | 来自求购撮合可用 |
| product_title | VARCHAR(200) | 否 | NULL | 商品标题快照 | 订单冗余信息 |
| price | DECIMAL(10,2) | 是 | 无 | 成交价 | 必填 |
| trade_location | VARCHAR(200) | 否 | NULL | 交易地点 | 面交地点 |
| trade_time | DATETIME | 否 | NULL | 约定交易时间 | 预约时间 |
| status | VARCHAR(20) | 否 | PENDING | 订单状态 | PENDING/CONFIRMED/COMPLETED/CANCELLED |
| buyer_confirmed | TINYINT | 否 | 0 | 买家确认 | 0=未确认，1=已确认 |
| seller_confirmed | TINYINT | 否 | 0 | 卖家确认 | 0=未确认，1=已确认 |
| create_time | DATETIME | 否 | 当前时间 | 创建时间 | 自动写入 |
| update_time | DATETIME | 否 | 当前时间 | 更新时间 | 自动更新 |
| deleted | TINYINT | 否 | 0 | 删除标记 | 软删除 |

### 索引/约束
- 主键：`id`
- 唯一键：`order_no`
- 普通索引：`idx_buyer_id`, `idx_seller_id`, `idx_product_id`, `idx_order_no`

---

## 2.5 `chat_room`（聊天室表）

### 表用途
存储用户之间围绕商品/求购建立的会话。

### 字段定义
| 字段 | 类型 | 必填 | 默认值 | 含义 | 定义规则 |
|---|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 聊天室ID | 主键 |
| product_id | BIGINT | 否 | NULL | 商品ID | 商品场景会话 |
| request_id | BIGINT | 否 | NULL | 求购ID | 求购场景会话 |
| user1_id | BIGINT | 是 | 无 | 用户1ID | 参与者 |
| user2_id | BIGINT | 是 | 无 | 用户2ID | 参与者 |
| last_message | TEXT | 否 | NULL | 最后一条消息 | 会话摘要 |
| last_message_time | DATETIME | 否 | NULL | 最后消息时间 | 排序展示用 |
| create_time | DATETIME | 否 | 当前时间 | 创建时间 | 自动写入 |
| update_time | DATETIME | 否 | 当前时间 | 更新时间 | 自动更新 |
| deleted | TINYINT | 否 | 0 | 删除标记 | 软删除 |

### 索引
- `idx_user1(user1_id)`
- `idx_user2(user2_id)`
- `idx_product(product_id)`

---

## 2.6 `message`（消息表）

### 表用途
存储聊天室内消息记录。

### 字段定义
| 字段 | 类型 | 必填 | 默认值 | 含义 | 定义规则 |
|---|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 消息ID | 主键 |
| room_id | BIGINT | 是 | 无 | 聊天室ID | 逻辑关联 chat_room |
| sender_id | BIGINT | 是 | 无 | 发送者ID | 逻辑关联 user |
| content | TEXT | 是 | 无 | 消息内容 | 必填 |
| type | VARCHAR(20) | 否 | TEXT | 消息类型 | TEXT=文本，IMAGE=图片 |
| read_status | TINYINT | 否 | 0 | 已读状态 | 0=未读，1=已读 |
| create_time | DATETIME | 否 | 当前时间 | 创建时间 | 自动写入 |
| deleted | TINYINT | 否 | 0 | 删除标记 | 软删除 |

### 索引
- `idx_room_id(room_id)`
- `idx_sender_id(sender_id)`

---

## 2.7 `comment`（评论表）

### 表用途
存储商品或求购下的评论与回复。

### 字段定义
| 字段 | 类型 | 必填 | 默认值 | 含义 | 定义规则 |
|---|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 评论ID | 主键 |
| user_id | BIGINT | 是 | 无 | 评论用户ID | 逻辑关联 user |
| product_id | BIGINT | 否 | NULL | 商品ID | 商品评论时使用 |
| request_id | BIGINT | 否 | NULL | 求购ID | 求购评论时使用 |
| content | TEXT | 是 | 无 | 评论内容 | 必填 |
| parent_id | BIGINT | 否 | NULL | 父评论ID | 回复场景使用 |
| create_time | DATETIME | 否 | 当前时间 | 创建时间 | 自动写入 |
| update_time | DATETIME | 否 | 当前时间 | 更新时间 | 自动更新 |
| deleted | TINYINT | 否 | 0 | 删除标记 | 软删除 |

### 索引
- `idx_user_id(user_id)`
- `idx_product_id(product_id)`
- `idx_parent_id(parent_id)`

---

## 2.8 `review`（评价表）

### 表用途
存储交易完成后的互评信息。

### 字段定义
| 字段 | 类型 | 必填 | 默认值 | 含义 | 定义规则 |
|---|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 评价ID | 主键 |
| order_id | BIGINT | 是 | 无 | 订单ID | 关联 orders |
| reviewer_id | BIGINT | 是 | 无 | 评价人ID | 关联 user |
| reviewee_id | BIGINT | 是 | 无 | 被评价人ID | 关联 user |
| rating | INT | 是 | 无 | 评分 | 约定 1-5 |
| content | TEXT | 否 | NULL | 评价内容 | 文本 |
| tags | VARCHAR(255) | 否 | NULL | 标签 | JSON 字符串 |
| create_time | DATETIME | 否 | 当前时间 | 创建时间 | 自动写入 |
| update_time | DATETIME | 否 | 当前时间 | 更新时间 | 自动更新 |
| deleted | TINYINT | 否 | 0 | 删除标记 | 软删除 |

### 索引
- `idx_order_id(order_id)`
- `idx_reviewer_id(reviewer_id)`
- `idx_reviewee_id(reviewee_id)`

---

## 2.9 `user_want`（用户想要表）

### 表用途
存储用户对商品的“想要/收藏”关系。

### 字段定义
| 字段 | 类型 | 必填 | 默认值 | 含义 | 定义规则 |
|---|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 记录ID | 主键 |
| user_id | BIGINT | 是 | 无 | 用户ID | 关联 user |
| product_id | BIGINT | 是 | 无 | 商品ID | 关联 product |
| create_time | DATETIME | 否 | 当前时间 | 创建时间 | 自动写入 |

### 索引/约束
- 唯一键：`uk_user_product(user_id, product_id)`（同一用户对同一商品只能想要一次）
- 普通索引：`idx_user_id`, `idx_product_id`

---

## 2.10 `report`（举报表）

### 表用途
存储用户举报信息及处理结果。

### 字段定义
| 字段 | 类型 | 必填 | 默认值 | 含义 | 定义规则 |
|---|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 举报ID | 主键 |
| reporter_id | BIGINT | 是 | 无 | 举报人ID | 关联 user |
| reported_user_id | BIGINT | 否 | NULL | 被举报用户ID | 可空 |
| reported_product_id | BIGINT | 否 | NULL | 被举报商品ID | 可空 |
| reported_request_id | BIGINT | 否 | NULL | 被举报求购ID | 可空 |
| reason | VARCHAR(255) | 是 | 无 | 举报原因 | 必填 |
| description | TEXT | 否 | NULL | 详细描述 | 文本 |
| status | VARCHAR(20) | 否 | PENDING | 处理状态 | PENDING/PROCESSING/RESOLVED/REJECTED |
| handler_id | BIGINT | 否 | NULL | 处理人ID | 一般管理员 |
| handle_result | TEXT | 否 | NULL | 处理结果 | 文本 |
| create_time | DATETIME | 否 | 当前时间 | 创建时间 | 自动写入 |
| update_time | DATETIME | 否 | 当前时间 | 更新时间 | 自动更新 |
| deleted | TINYINT | 否 | 0 | 删除标记 | 软删除 |

### 索引
- `idx_reporter_id(reporter_id)`
- `idx_reported_user(reported_user_id)`

---

## 2.11 `announcement`（公告表）

### 表用途
存储平台公告/警告信息。

### 字段定义
| 字段 | 类型 | 必填 | 默认值 | 含义 | 定义规则 |
|---|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 公告ID | 主键 |
| title | VARCHAR(200) | 是 | 无 | 标题 | 必填 |
| content | TEXT | 是 | 无 | 内容 | 必填 |
| type | VARCHAR(20) | 否 | NOTICE | 类型 | NOTICE=公告，WARNING=警告 |
| status | TINYINT | 否 | 1 | 状态 | 0=禁用，1=启用 |
| create_time | DATETIME | 否 | 当前时间 | 创建时间 | 自动写入 |
| update_time | DATETIME | 否 | 当前时间 | 更新时间 | 自动更新 |
| deleted | TINYINT | 否 | 0 | 删除标记 | 软删除 |

---

## 2.12 `verification_code`（验证码表）

### 表用途
存储短信/邮箱验证码。

### 字段定义
| 字段 | 类型 | 必填 | 默认值 | 含义 | 定义规则 |
|---|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 记录ID | 主键 |
| phone | VARCHAR(20) | 否 | NULL | 手机号 | 手机验证码场景 |
| email | VARCHAR(100) | 否 | NULL | 邮箱 | 邮箱验证码场景 |
| code | VARCHAR(10) | 是 | 无 | 验证码 | 必填 |
| type | VARCHAR(20) | 是 | 无 | 验证码类型 | REGISTER/LOGIN/RESET/VERIFY |
| expired_at | DATETIME | 是 | 无 | 过期时间 | 必填 |
| used | TINYINT | 否 | 0 | 是否已使用 | 0=未使用，1=已使用 |
| create_time | DATETIME | 否 | 当前时间 | 创建时间 | 自动写入 |

### 索引
- `idx_phone(phone)`
- `idx_email(email)`

---

## 3. 通用字段与规则汇总

## 3.1 状态/标记字段规则
- 软删除：`deleted`（0=未删除，1=已删除）
- 布尔类：多用 `TINYINT`（如 `verified`、`used`、`buyer_confirmed`）
- 业务状态：多用 `VARCHAR(20)` + 约定枚举值（在注释中说明）

## 3.2 时间字段规则
- `create_time` 默认当前时间，记录首次写入时间
- `update_time` 自动跟随 UPDATE 语句变化（若该表定义了该字段）

## 3.3 金额字段规则
- 统一使用 `DECIMAL(10,2)`，避免浮点误差
- 典型字段：`price`、`original_price`、`budget_min`、`budget_max`

## 3.4 JSON文本字段规则
以下字段在当前 schema 中以字符串保存 JSON：
- `product.images`
- `purchase_request.images`
- `review.tags`

## 3.5 关联规则
- 当前仅保留逻辑外键（`*_id`），数据库层不做强外键约束
- 好处：迁移灵活、批量导入方便
- 风险：需要应用层保证引用完整性

---

## 4. 种子数据（初始化数据）说明

`schema.sql` 后半段包含可重复执行的基础种子数据：

- 管理员账号：`admin`（角色 `ADMIN`）
- 演示普通用户：`seller_amy`、`buyer_mike`
- 8 条基础商品数据（用于首页/推荐页快速展示）

### 幂等规则
- 用户：`INSERT ... ON DUPLICATE KEY UPDATE`（按 `username` 唯一键）
- 商品：`INSERT ... SELECT ... WHERE NOT EXISTS (...)`（按标题去重）

---

## 5. 命名规范（当前 schema 已采用）

- 表名：小写下划线（如 `purchase_request`）
- 字段名：小写下划线（如 `condition_level`）
- 索引名：`idx_` 前缀，唯一键按业务语义命名（如 `uk_user_product`）
- 角色/状态值：大写英文枚举值（如 `ADMIN`、`ON_SALE`）
