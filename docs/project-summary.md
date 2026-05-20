# 校园二手交易平台项目总览

## 1. 项目简介
这是一个面向校园场景的二手交易平台，采用前后端分离架构：
- 前端负责商品/求购浏览、发布、聊天、订单、投诉和后台管理页面
- 后端负责认证鉴权、业务处理、数据持久化、WebSocket 实时通信和管理端能力
- 交易模式以**线下当面交易**为主，平台主要提供信息发布、撮合沟通、信用评价和轻量订单能力

---

## 2. 技术栈

### 后端
- Java 17
- Spring Boot 3.2.0
- Spring MVC / Validation
- Spring Security + JWT
- MyBatis-Plus 3.5.5
- MySQL 8
- Redis
- WebSocket + STOMP + SockJS
- MinIO
- Elasticsearch 依赖已接入
- springdoc-openapi（Swagger/OpenAPI）
- Hutool
- Lombok

### 前端
- Vue 3.4
- Vite 5
- Vue Router 4
- Pinia
- Element Plus
- Axios
- SockJS Client
- STOMP JS

### 部署与运行
- Docker / Docker Compose
- Nginx（前端容器）
- Maven
- npm

---

## 3. 已实现功能

### 3.1 用户与认证
- 用户注册、登录、获取当前用户
- JWT 鉴权
- 学生认证资料提交
- 个人中心与公开用户主页
- 管理员查看用户、修改状态、重置密码、审核认证

### 3.2 商品交易
- 商品发布、编辑、删除、上架、下架
- 商品分页列表、详情查看、浏览量统计
- “想要”商品 / 取消“想要”
- 我的商品管理
- 管理员商品审核（通过/驳回）
- AI 商品搜索建议、AI 定价建议、AI 审核建议

### 3.3 求购系统
- 发布求购、编辑求购、删除求购、关闭求购
- 求购列表、求购详情、浏览量统计

### 3.4 聊天与订单
- 获取或创建聊天室
- 聊天室列表、聊天记录、消息已读
- HTTP 降级发送消息
- WebSocket/STOMP 实时聊天
- 创建订单、付款、确认交易、取消订单
- 退款申请、退款同意、退款拒绝
- 我的订单列表
- 订单评价

### 3.5 举报与风控
- 用户发起订单投诉
- 查看我的投诉记录
- 管理员查看投诉、处理投诉
- AI 投诉处理建议

### 3.6 前台页面与后台页面
- 首页、登录、注册
- 商品列表/详情/发布/我的商品
- 求购列表/详情/发布
- 个人中心、用户主页
- 聊天列表、聊天房间
- 我的订单
- 后台用户管理、认证审核、商品审核、投诉处理

---

## 4. 项目结构摘要

```text
homework/
├─ campus-trade-backend/   # Spring Boot 后端
├─ campus-trade-frontend/  # Vue 3 前端
└─ docs/                   # 项目文档
```

---

## 5. 后端类与接口总览

## 5.1 启动与通用类
| 名称 | 类型 | 作用 |
|---|---|---|
| CampusTradeApplication | 类 | Spring Boot 启动入口 |
| BaseEntity | 类 | 实体基类，统一 `id/createTime/updateTime/deleted` |
| Result<T> | 类 | 统一接口返回结构 |
| ErrorCode | 枚举 | 统一错误码 |

## 5.2 配置与安全类
| 名称 | 类型 | 作用 |
|---|---|---|
| SecurityConfig | 类 | Spring Security、JWT、CORS 配置 |
| JwtAuthenticationFilter | 类 | JWT 请求过滤 |
| JwtAuthenticationEntryPoint | 类 | 未认证访问处理 |
| JwtUtils | 类 | JWT 生成、解析、校验 |
| UserDetailsServiceImpl | 类 | Spring Security 用户加载 |
| MybatisPlusConfig | 类 | MyBatis-Plus 分页、自动填充 |
| RedisConfig | 类 | Redis 配置 |
| MinioConfig | 类 | MinIO 客户端配置 |
| WebSocketConfig | 类 | STOMP Broker、端点、消息路由配置 |
| WebSocketAuthChannelInterceptor | 类 | WebSocket 握手阶段 JWT 解析 |
| AiConfig | 类 | AI 客户端相关配置 |
| AiProperties | 类 | AI 配置属性载体 |

## 5.3 异常与 WebSocket 类
| 名称 | 类型 | 作用 |
|---|---|---|
| BusinessException | 类 | 业务异常 |
| GlobalExceptionHandler | 类 | 全局异常处理 |
| WebSocketController | 类 | WebSocket 消息处理入口 |
| WebSocketExceptionHandler | 类 | WebSocket 异常处理 |

## 5.4 Controller 类
| 名称 | 主要职责 | 关键接口/参数 |
|---|---|---|
| AuthController | 注册、登录、当前用户、学生认证 | `RegisterDTO`、`LoginDTO`、`SubmitVerificationDTO` |
| ProductController | 商品发布、列表、详情、上下架、想要、AI 建议 | `ProductDTO`、`AiSearchDTO`、`AiPricingDTO`、`page/size/keyword/category/conditionLevel/sortBy` |
| PurchaseRequestController | 求购发布、更新、关闭、列表、详情 | `PurchaseRequestDTO`、`page/size/keyword/category/sortBy` |
| ChatController | 聊天室、消息、订单、退款、评价 | `roomId`、`otherUserId`、`Message`、`OrderDTO`、`ReviewDTO`、`page/size/status/amount` |
| ReportController | 发起投诉、查看我的投诉 | `ReportCreateDTO`、`page/size/orderId` |
| UserProfileController | 查看公开用户主页 | `id` |
| AdminUserController | 用户管理、认证审核、密码重置 | `AdminResetPasswordDTO`、`page/size/keyword/role/status/verified/school` |
| AdminProductController | 商品审核、AI 审核建议 | `productId`、`auditStatus`、`keyword`、`auditComment` |
| AdminReportController | 投诉处理、AI 处理建议 | `reportId`、`ReportHandleDTO`、`status` |

## 5.5 Service 接口
| 名称 | 类型 | 作用 |
|---|---|---|
| UserService | 接口 | 用户注册登录、资料、后台用户管理 |
| ProductService | 接口 | 商品发布、列表、详情、审核、想要 |
| PurchaseRequestService | 接口 | 求购发布、详情、关闭、分页 |
| ChatService | 接口 | 聊天室、消息、已读 |
| OrderService | 接口 | 订单创建、付款、退款、确认、取消、评价 |
| ReviewService | 接口 | 评价相关能力 |
| ReportService | 接口 | 投诉创建、查询、处理 |
| AiAssistantService | 接口 | 搜索建议、定价建议、投诉建议、认证建议、商品审核建议 |

### 对应实现类
- UserServiceImpl
- ProductServiceImpl
- PurchaseRequestServiceImpl
- ChatServiceImpl
- OrderServiceImpl
- ReviewServiceImpl
- ReportServiceImpl
- AiAssistantServiceImpl

## 5.6 Mapper 接口
这些接口均基于 MyBatis-Plus `BaseMapper`：
- UserMapper
- ProductMapper
- PurchaseRequestMapper
- ChatRoomMapper
- MessageMapper
- OrderMapper
- ReviewMapper
- CommentMapper
- UserWantMapper
- ReportMapper

## 5.7 实体类（Entity）
| 名称 | 主要含义 |
|---|---|
| User | 用户、角色、认证状态、信用相关信息 |
| Product | 商品标题、描述、价格、分类、成色、图片、交易地点、审核状态等 |
| PurchaseRequest | 求购标题、预算区间、分类、图片、交易地点等 |
| ChatRoom | 买卖双方会话房间 |
| Message | 聊天消息 |
| Order | 订单、价格、交易信息、状态、退款流程 |
| Review | 订单评价、评分、内容、标签 |
| Comment | 评论数据 |
| UserWant | 用户想要商品关系 |
| Report | 投诉记录、原因、处理结果、状态 |

## 5.8 DTO / VO 类
| 名称 | 类型 | 说明 |
|---|---|---|
| LoginDTO | DTO | 登录参数 |
| RegisterDTO | DTO | 注册参数 |
| ProductDTO | DTO | 商品发布/编辑参数 |
| PurchaseRequestDTO | DTO | 求购发布/编辑参数 |
| OrderDTO | DTO | 创建订单参数 |
| ReviewDTO | DTO | 订单评价参数 |
| SubmitVerificationDTO | DTO | 学生认证提交参数 |
| ReportCreateDTO | DTO | 用户投诉参数 |
| ReportHandleDTO | DTO | 管理员处理投诉参数 |
| AdminResetPasswordDTO | DTO | 管理员重置密码参数 |
| AiSearchDTO | DTO | AI 搜索建议参数 |
| AiPricingDTO | DTO | AI 定价建议参数 |
| AiSuggestionResponse | DTO | AI 建议返回结果 |
| PublicUserProfileVO | VO | 公开用户主页展示对象 |

---

## 6. 前端模块总览

## 6.1 入口与基础模块
| 文件/模块 | 作用 |
|---|---|
| `src/main.js` | 创建 Vue 应用，挂载 Pinia、Router、Element Plus |
| `src/router/index.js` | 路由定义、登录校验、管理员权限校验 |
| `src/store/user.js` | 用户状态、token 持久化、登录注册、拉取当前用户 |
| `src/utils/request.js` | Axios 封装、JWT 注入、统一错误处理 |

## 6.2 前端 API 模块
| 文件 | 作用 |
|---|---|
| `src/api/auth.js` | 登录、注册、获取当前用户、提交认证 |
| `src/api/product.js` | 商品列表、详情、发布、编辑、上下架、想要 |
| `src/api/request.js` | 求购列表、详情、发布、编辑、关闭 |
| `src/api/chat.js` | 聊天室、消息、订单、退款、评价 |
| `src/api/report.js` | 投诉创建、我的投诉 |
| `src/api/admin.js` | 用户管理、认证审核、商品审核、投诉处理 |

## 6.3 页面（Views）
| 页面 | 作用 |
|---|---|
| Home.vue | 首页，展示推荐商品和最新求购 |
| Login.vue / Register.vue | 登录、注册 |
| Products.vue / ProductDetail.vue | 商品列表、商品详情 |
| Publish.vue / MyProducts.vue | 发布商品、我的商品管理 |
| Requests.vue / RequestDetail.vue / PublishRequest.vue | 求购列表、详情、发布求购 |
| Profile.vue / UserProfile.vue | 个人中心、公开用户主页 |
| Chat.vue / ChatRoom.vue | 聊天列表、聊天房间 |
| MyOrders.vue | 我的订单 |
| AdminUsers.vue | 后台用户管理 |
| AdminVerifications.vue | 后台认证审核 |
| AdminProducts.vue | 后台商品审核 |
| AdminReports.vue | 后台投诉处理 |

## 6.4 组件（Components）
| 组件 | 作用 |
|---|---|
| NavBar.vue | 顶部导航 |
| ProductCard.vue | 商品卡片 |
| RequestCard.vue | 求购卡片 |

> 说明：前端项目以 Vue 单文件组件和 JS 模块为主，没有像 Java 那样大量显式 `class/interface` 定义。

---

## 7. 关键参数摘要

## 7.1 认证与用户
- **LoginDTO**：`username`、`password`
- **RegisterDTO**：`username`、`password`、`nickname`、`phone`、`email`、`verificationCode`
- **SubmitVerificationDTO**：`studentId`、`school`
- **AdminResetPasswordDTO**：`newPassword`

## 7.2 商品与求购
- **ProductDTO**：`title`、`description`、`price`、`originalPrice`、`category`、`conditionLevel`、`images`、`tradeLocation`、`latitude`、`longitude`
- **PurchaseRequestDTO**：`title`、`description`、`budgetMin`、`budgetMax`、`category`、`images`、`tradeLocation`、`latitude`、`longitude`
- **商品列表查询参数**：`page`、`size`、`keyword`、`category`、`conditionLevel`、`sortBy`
- **求购列表查询参数**：`page`、`size`、`keyword`、`category`、`sortBy`

## 7.3 聊天、订单、评价
- **创建聊天室参数**：`productId`、`requestId`、`otherUserId`
- **聊天记录查询参数**：`roomId`、`page`、`size`
- **OrderDTO**：`productId`、`requestId`、`price`、`tradeLocation`、`tradeTime`
- **订单列表查询参数**：`page`、`size`、`status`
- **付款/退款参数**：`orderId`、`amount`
- **ReviewDTO**：`orderId`、`rating`、`content`、`tags`

## 7.4 举报与后台处理
- **ReportCreateDTO**：`orderId`、`reason`、`description`
- **ReportHandleDTO**：`status`、`handleResult`、`creditDelta`、`reportedUserStatus`
- **后台用户查询参数**：`page`、`size`、`keyword`、`role`、`status`、`verified`、`school`
- **后台商品查询参数**：`page`、`size`、`auditStatus`、`keyword`
- **后台投诉查询参数**：`page`、`size`、`status`

## 7.5 AI 相关
- **AiSearchDTO**：`query`、`category`、`conditionLevel`
- **AiPricingDTO**：`title`、`description`、`category`、`conditionLevel`、`originalPrice`
- **AiSuggestionResponse**：`enabled`、`success`、`scene`、`title`、`summary`、`suggestion`、`reason`、`rawContent`、`errorMessage`

---

## 8. 项目特点总结
- 覆盖了校园交易的完整核心链路：**认证 → 发布 → 浏览/搜索 → 聊天 → 订单 → 评价/投诉 → 后台治理**
- 后端按 `controller / service / mapper / entity / dto` 分层清晰
- 前端按 `views / api / store / router / components` 组织，便于继续扩展
- 已具备 AI 建议能力的接口与配置，但是否启用由 `application.yml` 中 `ai.enabled` 控制
- Elasticsearch、MinIO 已有依赖/配置基础，但应以当前接口和页面实际落地情况为准理解其使用范围
