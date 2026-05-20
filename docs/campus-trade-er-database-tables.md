# 核心 E-R 图对应数据库表

## 用户表 `user`

| 字段名 | 类型 | 说明 |
|---|---|---|
| id | BIGINT | 用户ID，主键，自增 |
| username | VARCHAR(50) | 用户名，唯一，用于登录 |
| password | VARCHAR(255) | 加密后的登录密码 |
| nickname | VARCHAR(50) | 用户昵称 |
| avatar | VARCHAR(255) | 头像地址 |
| phone | VARCHAR(20) | 手机号 |
| email | VARCHAR(100) | 邮箱 |
| student_id | VARCHAR(50) | 学号 |
| school | VARCHAR(100) | 学校 |
| campus | VARCHAR(100) | 校区 |
| dormitory | VARCHAR(100) | 宿舍楼 |
| verified | TINYINT | 是否已完成校园认证，0 表示未认证，1 表示已认证 |
| credit_score | INT | 用户信用分 |
| role | VARCHAR(20) | 用户角色，USER 表示普通用户，ADMIN 表示管理员 |
| status | TINYINT | 账号状态，0 表示禁用，1 表示正常 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 软删除标记，0 表示未删除，1 表示已删除 |

## 商品表 `product`

| 字段名 | 类型 | 说明 |
|---|---|---|
| id | BIGINT | 商品ID，主键，自增 |
| user_id | BIGINT | 发布用户ID，关联用户表 |
| title | VARCHAR(200) | 商品标题 |
| description | TEXT | 商品描述 |
| price | DECIMAL(10,2) | 商品售价 |
| original_price | DECIMAL(10,2) | 商品原价 |
| category | VARCHAR(50) | 商品分类 |
| condition_level | VARCHAR(20) | 商品新旧程度 |
| images | TEXT | 商品图片地址列表，JSON 格式 |
| trade_location | VARCHAR(200) | 交易地点 |
| latitude | DECIMAL(10,6) | 交易地点纬度 |
| longitude | DECIMAL(10,6) | 交易地点经度 |
| view_count | INT | 浏览次数 |
| want_count | INT | 想要次数 |
| status | VARCHAR(20) | 商品状态，ON_SALE 表示在售，SOLD 表示已售，OFF_SHELF 表示下架 |
| audit_status | VARCHAR(20) | 审核状态，PENDING 表示待审核，APPROVED 表示通过，REJECTED 表示驳回 |
| audit_comment | VARCHAR(500) | 审核备注 |
| audit_by | BIGINT | 审核人ID |
| audit_time | DATETIME | 审核时间 |
| audit_source | VARCHAR(20) | 审核来源，AI 表示智能审核，ADMIN 表示人工审核 |
| ai_audit_reason | TEXT | AI 审核理由 |
| manual_review_recommended | TINYINT | 是否建议人工复核 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 软删除标记 |

## 求购表 `purchase_request`

| 字段名 | 类型 | 说明 |
|---|---|---|
| id | BIGINT | 求购ID，主键，自增 |
| user_id | BIGINT | 发布用户ID，关联用户表 |
| title | VARCHAR(200) | 求购标题 |
| description | TEXT | 求购描述 |
| budget_min | DECIMAL(10,2) | 最低预算 |
| budget_max | DECIMAL(10,2) | 最高预算 |
| category | VARCHAR(50) | 求购分类 |
| images | TEXT | 参考图片地址列表，JSON 格式 |
| trade_location | VARCHAR(200) | 期望交易地点 |
| latitude | DECIMAL(10,6) | 交易地点纬度 |
| longitude | DECIMAL(10,6) | 交易地点经度 |
| view_count | INT | 浏览次数 |
| status | VARCHAR(20) | 求购状态，ACTIVE 表示进行中，CLOSED 表示已关闭 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 软删除标记 |

## 订单表 `orders`

| 字段名 | 类型 | 说明 |
|---|---|---|
| id | BIGINT | 订单ID，主键，自增 |
| order_no | VARCHAR(50) | 订单编号，唯一 |
| buyer_id | BIGINT | 买家ID，关联用户表 |
| seller_id | BIGINT | 卖家ID，关联用户表 |
| product_id | BIGINT | 商品ID，关联商品表 |
| request_id | BIGINT | 求购ID，关联求购表 |
| product_title | VARCHAR(200) | 商品标题快照 |
| price | DECIMAL(10,2) | 成交价格 |
| trade_location | VARCHAR(200) | 约定交易地点 |
| trade_time | DATETIME | 约定交易时间 |
| source_path | VARCHAR(255) | 订单来源路径 |
| status | VARCHAR(20) | 订单状态，PENDING 表示待交易，CONFIRMED 表示已确认，COMPLETED 表示已完成，CANCELLED 表示已取消 |
| buyer_confirmed | TINYINT | 买家是否确认交易 |
| seller_confirmed | TINYINT | 卖家是否确认交易 |
| payment_status | VARCHAR(20) | 支付状态，UNPAID 表示未付款，PAID 表示已付款，REFUNDED 表示已退款 |
| refund_status | VARCHAR(20) | 退款状态，NONE 表示无退款，APPLYING 表示申请中，APPROVED 表示已同意，REJECTED 表示已拒绝 |
| paid_amount | DECIMAL(10,2) | 实际付款金额 |
| paid_time | DATETIME | 付款时间 |
| refund_amount | DECIMAL(10,2) | 退款金额 |
| refund_time | DATETIME | 退款时间 |
| rejected_by | BIGINT | 拒绝订单的用户ID |
| rejected_at | DATETIME | 拒绝订单时间 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 软删除标记 |

## 聊天室表 `chat_room`

| 字段名 | 类型 | 说明 |
|---|---|---|
| id | BIGINT | 聊天室ID，主键，自增 |
| product_id | BIGINT | 商品ID，商品相关聊天时使用 |
| request_id | BIGINT | 求购ID，求购相关聊天时使用 |
| user1_id | BIGINT | 聊天参与用户1ID |
| user2_id | BIGINT | 聊天参与用户2ID |
| last_message | TEXT | 最后一条消息内容 |
| last_message_time | DATETIME | 最后一条消息时间 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 软删除标记 |

## 消息表 `message`

| 字段名 | 类型 | 说明 |
|---|---|---|
| id | BIGINT | 消息ID，主键，自增 |
| room_id | BIGINT | 聊天室ID，关联聊天室表 |
| sender_id | BIGINT | 发送者ID，关联用户表 |
| content | TEXT | 消息内容 |
| type | VARCHAR(20) | 消息类型，TEXT 表示文本，IMAGE 表示图片 |
| read_status | TINYINT | 已读状态，0 表示未读，1 表示已读 |
| create_time | DATETIME | 创建时间 |
| deleted | TINYINT | 软删除标记 |

## 评价表 `review`

| 字段名 | 类型 | 说明 |
|---|---|---|
| id | BIGINT | 评价ID，主键，自增 |
| order_id | BIGINT | 订单ID，关联订单表 |
| reviewer_id | BIGINT | 评价人ID，关联用户表 |
| reviewee_id | BIGINT | 被评价人ID，关联用户表 |
| rating | INT | 评分，范围为 1 到 5 |
| content | TEXT | 评价内容 |
| tags | VARCHAR(255) | 评价标签，JSON 格式 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 软删除标记 |

## 举报表 `report`

| 字段名 | 类型 | 说明 |
|---|---|---|
| id | BIGINT | 举报ID，主键，自增 |
| reporter_id | BIGINT | 举报人ID，关联用户表 |
| reported_user_id | BIGINT | 被举报用户ID |
| reported_product_id | BIGINT | 被举报商品ID |
| reported_request_id | BIGINT | 被举报求购ID |
| order_id | BIGINT | 关联订单ID |
| reason | VARCHAR(255) | 举报原因 |
| description | TEXT | 举报详细描述 |
| status | VARCHAR(20) | 处理状态，PENDING 表示待处理，PROCESSING 表示处理中，RESOLVED 表示已解决，REJECTED 表示已拒绝 |
| handler_id | BIGINT | 处理人ID，通常为管理员ID |
| handle_result | TEXT | 处理结果 |
| appeal_level | INT | 投诉层级，1 表示首次投诉，2 表示二次投诉 |
| parent_report_id | BIGINT | 父投诉ID |
| decision_source | VARCHAR(20) | 处理来源，AI 表示智能处理，ADMIN 表示人工处理 |
| ai_decision_reason | TEXT | AI 处理理由 |
| finalized | TINYINT | 是否终局 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 软删除标记 |
