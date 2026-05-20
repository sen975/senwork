# 校园交易后端完整文档（接口 + 类职责 + 方法 + 技术栈）

## 1. 技术栈总览

### 1.1 基础框架
- Spring Boot 3.2.0（主框架）
- Java 17
- Spring MVC（REST）
- Spring Validation（参数校验）
- Spring Security（鉴权）

### 1.2 数据与中间件
- MySQL（主数据库）
- Redis（缓存/结构化数据）
- Elasticsearch（检索依赖已接入）
- MinIO（对象存储）

### 1.3 持久化与工具
- MyBatis-Plus（CRUD、分页、逻辑删除、自动填充）
- JWT（jjwt）
- WebSocket + STOMP + SockJS（实时聊天）
- springdoc-openapi（接口文档）
- Hutool（工具类）

---

## 2. 全局约定

### 2.1 统一响应
所有接口统一返回：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

封装类：`com.campustrade.common.Result<T>`

### 2.2 错误码
错误码枚举：`com.campustrade.common.ErrorCode`
- 通用：200/400/401/403/404/405/500
- 业务：用户、商品、订单、聊天等分域错误码

### 2.3 鉴权策略
Spring Security 放行路径（无需登录）：
- `/api/auth/**`
- `/api/products`、`/api/products/{id}`
- `/api/requests`、`/api/requests/{id}`
- `/ws/**`
- `/swagger-ui/**`、`/v3/api-docs/**`

其余接口默认需登录。

---

## 3. 全部对外接口文档

## 3.1 认证模块（AuthController）
基础路径：`/api/auth`

1. `POST /register` 用户注册
   - 入参：`RegisterDTO`
   - 出参：`Result<User>`（含 token）

2. `POST /login` 用户登录
   - 入参：`LoginDTO`
   - 出参：`Result<User>`（含 token）

3. `GET /me` 获取当前用户
   - 鉴权：需要（未登录返回 401）
   - 出参：`Result<User>`

---

## 3.2 商品模块（ProductController）
基础路径：`/api/products`

1. `POST /` 发布商品（需登录）
   - 入参：`ProductDTO`
   - 出参：`Result<Product>`

2. `PUT /{id}` 更新商品（需登录）
   - 入参：`ProductDTO`
   - 出参：`Result<Product>`

3. `DELETE /{id}` 删除商品（需登录）
   - 出参：`Result<Void>`

4. `PUT /{id}/off-shelf` 下架商品（需登录）
   - 出参：`Result<Void>`

5. `PUT /{id}/on-shelf` 上架商品（需登录）
   - 出参：`Result<Void>`

6. `GET /{id}` 商品详情（可匿名）
   - 出参：`Result<Product>`

7. `GET /` 商品分页列表（可匿名）
   - Query：`page,size,keyword,category,conditionLevel,sortBy`
   - 出参：`Result<Page<Product>>`

8. `POST /{id}/want` 想要商品（需登录）
   - 出参：`Result<Void>`

9. `DELETE /{id}/want` 取消想要（需登录）
   - 出参：`Result<Void>`

---

## 3.3 求购模块（PurchaseRequestController）
基础路径：`/api/requests`

1. `POST /` 发布求购（需登录）
   - 入参：`PurchaseRequestDTO`
   - 出参：`Result<PurchaseRequest>`

2. `PUT /{id}` 更新求购（需登录）
   - 入参：`PurchaseRequestDTO`
   - 出参：`Result<PurchaseRequest>`

3. `DELETE /{id}` 删除求购（需登录）
   - 出参：`Result<Void>`

4. `PUT /{id}/close` 关闭求购（需登录）
   - 出参：`Result<Void>`

5. `GET /{id}` 求购详情（可匿名）
   - 出参：`Result<PurchaseRequest>`

6. `GET /` 求购分页列表（可匿名）
   - Query：`page,size,keyword,category,sortBy`
   - 出参：`Result<Page<PurchaseRequest>>`

---

## 3.4 聊天与订单模块（ChatController）
基础路径：`/api/chat`

1. `POST /room` 获取或创建聊天室（需登录）
   - Query：`productId?`、`requestId?`、`otherUserId`
   - 出参：`Result<ChatRoom>`

2. `GET /rooms` 获取我的聊天室列表（需登录）
   - 出参：`Result<List<ChatRoom>>`

3. `GET /room/{roomId}/messages` 获取聊天记录（需登录）
   - Query：`page,size`
   - 出参：`Result<Page<Message>>`

4. `PUT /room/{roomId}/read` 标记消息已读（需登录）
   - 出参：`Result<Void>`

5. `POST /room/{roomId}/message` 发送消息（HTTP降级通道，需登录）
   - Body：`Message`（实际使用 `content/type`）
   - 出参：`Result<Void>`

6. `POST /order` 创建订单（需登录）
   - 入参：`OrderDTO`
   - 出参：`Result<Order>`

7. `PUT /order/{orderId}/confirm` 确认交易（需登录）
   - 出参：`Result<Order>`

8. `PUT /order/{orderId}/cancel` 取消订单（需登录）
   - 出参：`Result<Void>`

9. `GET /orders` 获取我的订单（需登录）
   - Query：`page,size,status`
   - 出参：`Result<Page<Order>>`

---

## 3.5 WebSocket/STOMP 模块（WebSocketController + WebSocketConfig）

### 连接与路由
- STOMP 连接端点：`/ws`（SockJS）
- 应用发送前缀：`/app`
- 订阅主题前缀：`/topic`、`/queue`
- 用户队列前缀：`/user`

### 消息接口
1. `@MessageMapping("/chat.send/{roomId}")`
   - 客户端发送地址：`/app/chat.send/{roomId}`
   - 作用：发送聊天消息

2. `@MessageMapping("/chat.typing/{roomId}")`
   - 客户端发送地址：`/app/chat.typing/{roomId}`
   - 作用：输入状态标记

### 广播
- 服务端广播房间消息：`/topic/room/{roomId}`

---

## 4. 后端所有类说明（作用 + 内置函数）

> 说明：以下“内置函数”指源码中显式定义的方法。实体/DTO 使用 Lombok 自动生成 getter/setter，不在源码里逐一展开。

## 4.1 启动层

### 1) `CampusTradeApplication`
- 作用：Spring Boot 启动入口，`@MapperScan` 扫描 Mapper
- 方法：
  - `main(String[] args)`

---

## 4.2 common 层

### 2) `BaseEntity`
- 作用：实体基类（`id/createTime/updateTime/deleted`）
- 显式方法：无（Lombok）

### 3) `ErrorCode`（enum）
- 作用：统一业务错误码定义
- 方法：
  - `getCode()`
  - `getMessage()`

### 4) `Result<T>`
- 作用：统一响应体
- 方法：
  - `success()`
  - `success(T data)`
  - `success(String message, T data)`
  - `error(String message)`
  - `error(Integer code, String message)`

---

## 4.3 config 层

### 5) `SecurityConfig`
- 作用：配置 Spring Security、JWT 过滤器、CORS
- 方法：
  - `passwordEncoder()`
  - `authenticationManager(AuthenticationConfiguration)`
  - `filterChain(HttpSecurity, JwtAuthenticationFilter, JwtAuthenticationEntryPoint)`
  - `corsConfigurationSource()`

### 6) `WebSocketConfig`
- 作用：配置 STOMP broker、端点、入站拦截器
- 方法：
  - `configureMessageBroker(MessageBrokerRegistry)`
  - `registerStompEndpoints(StompEndpointRegistry)`
  - `configureClientInboundChannel(ChannelRegistration)`

### 7) `WebSocketAuthChannelInterceptor`
- 作用：拦截 STOMP CONNECT，从 Header 中解析 JWT 并注入 Principal
- 方法：
  - `preSend(Message<?>, MessageChannel)`

### 8) `MybatisPlusConfig`
- 作用：分页插件 + 自动填充（创建/更新时间）
- 方法：
  - `mybatisPlusInterceptor()`
  - `insertFill(MetaObject)`
  - `updateFill(MetaObject)`

### 9) `RedisConfig`
- 作用：`RedisTemplate<String, Object>` 序列化配置
- 方法：
  - `redisTemplate(RedisConnectionFactory)`

### 10) `MinioConfig`
- 作用：构建 `MinioClient`
- 方法：
  - `minioClient()`

---

## 4.4 security 层

### 11) `JwtUtils`
- 作用：JWT 生成、解析、校验
- 方法：
  - `generateToken(Long userId, String username)`
  - `getUsernameFromToken(String token)`
  - `getUserIdFromToken(String token)`
  - `validateToken(String token)`
  - `isTokenExpired(String token)`
  - 私有：`getSigningKey()`、`createToken(...)`、`getClaimsFromToken(...)`

### 12) `JwtAuthenticationFilter`
- 作用：每次请求提取 Bearer Token，认证成功后写入 `SecurityContext`
- 方法：
  - `doFilterInternal(...)`
  - 私有：`getTokenFromRequest(HttpServletRequest)`

### 13) `JwtAuthenticationEntryPoint`
- 作用：未授权访问返回统一 401 JSON
- 方法：
  - `commence(HttpServletRequest, HttpServletResponse, AuthenticationException)`

### 14) `UserDetailsServiceImpl`
- 作用：按 username 加载用户并转为 Spring Security `UserDetails`
- 方法：
  - `loadUserByUsername(String username)`

---

## 4.5 controller 层

### 15) `AuthController`
- 作用：注册/登录/当前用户
- 方法：
  - `register(RegisterDTO)`
  - `login(LoginDTO)`
  - `getCurrentUser(UserDetails)`

### 16) `ProductController`
- 作用：商品发布、编辑、上下架、详情、列表、想要/取消
- 方法：
  - `publishProduct(...)`
  - `updateProduct(...)`
  - `deleteProduct(...)`
  - `offShelfProduct(...)`
  - `onShelfProduct(...)`
  - `getProductDetail(...)`
  - `getProductPage(...)`
  - `wantProduct(...)`
  - `unWantProduct(...)`

### 17) `PurchaseRequestController`
- 作用：求购发布、编辑、删除、关闭、详情、列表
- 方法：
  - `publishRequest(...)`
  - `updateRequest(...)`
  - `deleteRequest(...)`
  - `closeRequest(...)`
  - `getRequestDetail(Long id)`
  - `getRequestPage(...)`

### 18) `ChatController`
- 作用：聊天室、消息、订单相关 REST 接口
- 方法：
  - `getOrCreateRoom(...)`
  - `getMyRooms(...)`
  - `getMessages(...)`
  - `markAsRead(...)`
  - `sendMessage(...)`
  - `createOrder(...)`
  - `confirmOrder(...)`
  - `cancelOrder(...)`
  - `getMyOrders(...)`
  - 私有：`getCurrentUser(UserDetails)`

---

## 4.6 websocket 层

### 19) `WebSocketController`
- 作用：聊天消息 STOMP 入口
- 方法：
  - `sendMessage(Long roomId, Message message, Principal principal)`
  - `handleTyping(Long roomId, SimpMessageHeaderAccessor)`

---

## 4.7 service 接口层

### 20) `UserService`
- 作用：用户业务接口
- 方法：
  - `register(RegisterDTO)`
  - `login(LoginDTO)`
  - `getUserByUsername(String)`
  - `getUserById(Long)`
  - `updateProfile(Long, User)`
  - `verifyStudent(Long, String, String)`
  - `updateCreditScore(Long, Integer)`

### 21) `ProductService`
- 作用：商品业务接口
- 方法：
  - `publishProduct(...)`
  - `updateProduct(...)`
  - `deleteProduct(...)`
  - `offShelfProduct(...)`
  - `onShelfProduct(...)`
  - `getProductDetail(...)`
  - `getProductPage(...)`
  - `wantProduct(...)`
  - `unWantProduct(...)`
  - `incrementViewCount(Long)`

### 22) `PurchaseRequestService`
- 作用：求购业务接口
- 方法：
  - `publishRequest(...)`
  - `updateRequest(...)`
  - `deleteRequest(...)`
  - `closeRequest(...)`
  - `getRequestDetail(Long)`
  - `getRequestPage(...)`
  - `incrementViewCount(Long)`

### 23) `OrderService`
- 作用：订单业务接口
- 方法：
  - `createOrder(Long, OrderDTO)`
  - `confirmOrder(Long, Long)`
  - `cancelOrder(Long, Long)`
  - `getUserOrders(Long, Integer, Integer, String)`
  - `getByOrderNo(String)`

### 24) `ChatService`
- 作用：聊天业务接口
- 方法：
  - `getOrCreateRoom(Long, Long, Long, Long)`
  - `getUserRooms(Long)`
  - `getMessages(Long, Long, Integer, Integer)`
  - `sendMessage(Long, Long, String, String)`
  - `markAsRead(Long, Long)`
  - `getUnreadCount(Long)`

---

## 4.8 service.impl 实现层

### 25) `UserServiceImpl`
- 作用：用户注册登录、资料与认证管理、信用分调整
- 方法：
  - `register(RegisterDTO)`
  - `login(LoginDTO)`
  - `getUserByUsername(String)`
  - `getUserById(Long)`
  - `updateProfile(Long, User)`
  - `verifyStudent(Long, String, String)`
  - `updateCreditScore(Long, Integer)`

### 26) `ProductServiceImpl`
- 作用：商品发布管理、检索分页、想要关系维护
- 方法：
  - `publishProduct(...)`
  - `updateProduct(...)`
  - `deleteProduct(...)`
  - `offShelfProduct(...)`
  - `onShelfProduct(...)`
  - `getProductDetail(...)`
  - `getProductPage(...)`
  - `wantProduct(...)`
  - `unWantProduct(...)`
  - `incrementViewCount(Long)`

### 27) `PurchaseRequestServiceImpl`
- 作用：求购发布管理、分页检索、浏览量维护
- 方法：
  - `publishRequest(...)`
  - `updateRequest(...)`
  - `deleteRequest(...)`
  - `closeRequest(...)`
  - `getRequestDetail(Long)`
  - `getRequestPage(...)`
  - `incrementViewCount(Long)`

### 28) `OrderServiceImpl`
- 作用：订单创建/确认/取消，商品与求购状态联动
- 方法：
  - `createOrder(Long, OrderDTO)`
  - `confirmOrder(Long, Long)`
  - `cancelOrder(Long, Long)`
  - `getUserOrders(Long, Integer, Integer, String)`
  - `getByOrderNo(String)`

### 29) `ChatServiceImpl`
- 作用：聊天室创建、消息查询发送、已读与未读计数
- 方法：
  - `getOrCreateRoom(...)`
  - `getUserRooms(Long)`
  - `getMessages(...)`
  - `sendMessage(...)`
  - `markAsRead(Long, Long)`
  - `getUnreadCount(Long)`
  - 私有：`fillRoomUsers(...)`、`validateRoomMember(...)`、`getUnreadCountByRoom(...)`

---

## 4.9 mapper 数据访问层

### 30) `UserMapper`
- 作用：用户表基础 CRUD（继承 BaseMapper）
- 显式方法：无

### 31) `ProductMapper`
- 作用：商品表基础 CRUD
- 显式方法：无

### 32) `PurchaseRequestMapper`
- 作用：求购表基础 CRUD
- 显式方法：无

### 33) `OrderMapper`
- 作用：订单表基础 CRUD
- 显式方法：无

### 34) `ChatRoomMapper`
- 作用：聊天室表基础 CRUD
- 显式方法：无

### 35) `MessageMapper`
- 作用：消息表 CRUD + 已读批量更新
- 方法：
  - `markRoomMessagesAsRead(Long roomId, Long userId)`

### 36) `UserWantMapper`
- 作用：用户想要关系表 CRUD
- 显式方法：无

### 37) `CommentMapper`
- 作用：评论表 CRUD
- 显式方法：无

### 38) `ReviewMapper`
- 作用：评价表 CRUD
- 显式方法：无

---

## 4.10 dto 层

### 39) `LoginDTO`
- 作用：登录请求参数
- 字段：`username/password`（`@NotBlank`）

### 40) `RegisterDTO`
- 作用：注册请求参数
- 字段：`username/password/nickname/phone/email/verificationCode`
- 含正则校验（用户名、密码、手机号、邮箱）

### 41) `ProductDTO`
- 作用：商品发布/编辑参数
- 关键校验：`title` 非空、`price` 非空且 > 0

### 42) `PurchaseRequestDTO`
- 作用：求购发布/编辑参数
- 关键校验：`title` 非空

### 43) `OrderDTO`
- 作用：创建订单参数
- 字段：`productId/requestId/price/tradeLocation/tradeTime`
- 方法：
  - `isTargetValid()`（`@AssertTrue`：productId 与 requestId 不能同时为空）

### 44) `ReviewDTO`
- 作用：评价参数
- 关键校验：`orderId` 非空、`rating` 1~5

---

## 4.11 entity 层

### 45) `User`
- 作用：用户实体（账号、资料、认证、信用、角色、状态）
- 扩展字段：`token`（非表字段）

### 46) `Product`
- 作用：商品实体
- 扩展字段：`user`、`isWanted`（非表字段）

### 47) `PurchaseRequest`
- 作用：求购实体
- 扩展字段：`user`（非表字段）

### 48) `Order`
- 作用：订单实体
- 扩展字段：`buyer/seller/product`（非表字段）

### 49) `ChatRoom`
- 作用：聊天室实体（关联商品或求购）
- 扩展字段：`user1/user2/unreadCount`（非表字段）

### 50) `Message`
- 作用：消息实体（roomId/senderId/content/type/readStatus）
- 扩展字段：`sender`（非表字段）

### 51) `UserWant`
- 作用：用户-商品“想要”关系实体

### 52) `Comment`
- 作用：评论实体
- 扩展字段：`user/parent`

### 53) `Review`
- 作用：交易评价实体
- 扩展字段：`reviewer/reviewee`

---

## 4.12 exception 层

### 54) `BusinessException`
- 作用：业务异常，支持携带业务 code
- 构造器：
  - `BusinessException(String message)`
  - `BusinessException(ErrorCode errorCode)`
  - `BusinessException(Integer code, String message)`

### 55) `GlobalExceptionHandler`
- 作用：统一异常处理
- 方法：
  - `handleBusinessException(BusinessException)`
  - `handleValidationException(MethodArgumentNotValidException)`
  - `handleBindException(BindException)`
  - `handleException(Exception)`

---

## 5. 补充说明

1. 当前代码中 `ReviewDTO / ReviewMapper / CommentMapper` 已定义，但未见对应 Controller 暴露 REST 接口。
2. 聊天采用“双通道”：
   - 主通道：WebSocket STOMP（实时）
   - 备通道：HTTP `POST /api/chat/room/{roomId}/message`（降级）
3. `MessageMapper.markRoomMessagesAsRead(...)` 是已读状态批量更新关键 SQL。

---

## 6. 推荐联调顺序（前后端）

1. Auth：注册/登录拿 token
2. 商品或求购：列表 → 详情
3. 聊天：创建房间 → 拉历史消息 → WebSocket 订阅房间
4. 已读：进入聊天后调用 `/room/{id}/read`
5. 订单：聊天内创建订单 → 双方确认/取消 → 订单列表查询

---

## 7. 接口示例请求/响应 JSON 速查表（前端联调可直接复制）

> 约定：
> - Base URL：`http://localhost:8080`
> - 需要登录的接口请带 Header：`Authorization: Bearer <token>`
> - 响应统一结构：`{ code, message, data }`

### 7.1 登录

**请求**

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "test_user",
  "password": "abc12345"
}
```

**成功响应**

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "id": 1,
    "username": "test_user",
    "nickname": "测试用户",
    "role": "USER",
    "status": 1,
    "token": "eyJhbGciOi..."
  }
}
```

---

### 7.2 商品列表

**请求**

```http
GET /api/products?page=1&size=10&keyword=耳机&sortBy=price_asc
```

**成功响应（示例）**

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 101,
        "title": "索尼耳机",
        "price": 199.00,
        "status": "ON_SALE",
        "user": {
          "id": 8,
          "nickname": "卖家A"
        }
      }
    ],
    "total": 1,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

---

### 7.3 创建/获取聊天室

**请求**

```http
POST /api/chat/room?productId=101&otherUserId=8
Authorization: Bearer <token>
```

**成功响应**

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 16,
    "productId": 101,
    "requestId": null,
    "user1Id": 1,
    "user2Id": 8,
    "lastMessage": "",
    "lastMessageTime": null,
    "unreadCount": 0
  }
}
```

---

### 7.4 拉取聊天记录

**请求**

```http
GET /api/chat/room/16/messages?page=1&size=20
Authorization: Bearer <token>
```

**成功响应（示例）**

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 9001,
        "roomId": 16,
        "senderId": 1,
        "content": "你好，这个还在吗？",
        "type": "TEXT",
        "readStatus": 0,
        "createTime": "2026-04-14T10:30:00",
        "sender": {
          "id": 1,
          "nickname": "买家B"
        }
      }
    ],
    "total": 1,
    "size": 20,
    "current": 1,
    "pages": 1
  }
}
```

---

### 7.5 标记已读

**请求**

```http
PUT /api/chat/room/16/read
Authorization: Bearer <token>
```

**成功响应**

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

---

### 7.6 HTTP 降级发送消息

**请求**

```http
POST /api/chat/room/16/message
Authorization: Bearer <token>
Content-Type: application/json

{
  "content": "我下午可以当面交易",
  "type": "TEXT"
}
```

**成功响应**

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

---

### 7.7 WebSocket 实时发送（STOMP）

#### 连接
- URL：`ws://localhost:8080/ws`（SockJS）
- CONNECT Header：

```text
Authorization: Bearer <token>
```

#### 发送消息
- destination：`/app/chat.send/16`
- body：

```json
{
  "content": "实时消息测试",
  "type": "TEXT"
}
```

#### 订阅房间
- topic：`/topic/room/16`

---

### 7.8 创建订单

**请求**

```http
POST /api/chat/order
Authorization: Bearer <token>
Content-Type: application/json

{
  "productId": 101,
  "price": 188.00,
  "tradeLocation": "图书馆门口",
  "tradeTime": "2026-04-15T18:30:00"
}
```

**成功响应（示例）**

```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 3001,
    "orderNo": "CT1234567890123",
    "buyerId": 1,
    "sellerId": 8,
    "productId": 101,
    "status": "PENDING",
    "buyerConfirmed": 0,
    "sellerConfirmed": 0
  }
}
```

---

### 7.9 确认订单

**请求**

```http
PUT /api/chat/order/3001/confirm
Authorization: Bearer <token>
```

**成功响应（示例）**

```json
{
  "code": 200,
  "message": "确认成功",
  "data": {
    "id": 3001,
    "status": "CONFIRMED",
    "buyerConfirmed": 1,
    "sellerConfirmed": 0
  }
}
```

---

### 7.10 取消订单

**请求**

```http
PUT /api/chat/order/3001/cancel
Authorization: Bearer <token>
```

**成功响应**

```json
{
  "code": 200,
  "message": "取消成功",
  "data": null
}
```

---

### 7.11 我的订单列表

**请求**

```http
GET /api/chat/orders?page=1&size=10&status=PENDING
Authorization: Bearer <token>
```

**成功响应（示例）**

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 3001,
        "orderNo": "CT1234567890123",
        "status": "PENDING",
        "price": 188.00,
        "productTitle": "索尼耳机"
      }
    ],
    "total": 1,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

---

### 7.12 统一错误响应示例

**401 未登录/令牌失效**

```json
{
  "code": 401,
  "message": "未授权，请先登录",
  "data": null
}
```

**400 参数校验失败**

```json
{
  "code": 400,
  "message": "价格不能为空",
  "data": null
}
```

**500 服务器异常**

```json
{
  "code": 500,
  "message": "服务器内部错误",
  "data": null
}
```

