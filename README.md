# 校园二手交易平台

一个安全、便捷、以物易物和现金交易并存的校园社区平台。

## 项目简介

### 平台定位
- **定位**：一个安全、便捷、以物易物和现金交易并存的校园社区平台
- **核心**：不是"卖东西"，而是"发布需求"和"发布闲置"的信息对接平台
- **关键**：促成买卖双方线下当面交易，平台主要提供信息发布、搜索匹配、沟通桥梁和信用背书

### 核心特色
1. **校园身份认证**：通过学号/校园邮箱验证真实学生身份，建立信任基础
2. **发布求购**：用户可发布"我想要xxx"的需求帖子，卖家可主动联系
3. **即时通讯**：集成WebSocket的实时聊天，买卖双方可就价格、交易时间地点进行沟通
4. **信用体系**：交易完成后互评，形成信用分和等级
5. **轻量订单**：生成简易订单，记录买卖双方、商品、价格、约定交易时间地点

## 技术栈

### 后端
- Spring Boot 3.2.0
- Spring Security + JWT
- MyBatis-Plus 3.5.5
- MySQL 8.0
- Redis
- WebSocket (STOMP)
- Elasticsearch
- MinIO (对象存储)

### 前端
- Vue 3.4
- Vue Router 4
- Pinia
- Element Plus
- Axios
- SockJS + STOMP

## 项目结构

```
homework/
├── campus-trade-backend/          # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/campustrade/
│   │   │   │   ├── common/        # 通用类
│   │   │   │   ├── config/        # 配置类
│   │   │   │   ├── controller/    # 控制器
│   │   │   │   ├── dto/           # 数据传输对象
│   │   │   │   ├── entity/        # 实体类
│   │   │   │   ├── exception/     # 异常处理
│   │   │   │   ├── mapper/        # Mapper接口
│   │   │   │   ├── security/      # 安全相关
│   │   │   │   ├── service/       # 服务层
│   │   │   │   └── websocket/     # WebSocket
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── schema.sql     # 数据库脚本
│   │   └── test/
│   └── pom.xml
│
└── campus-trade-frontend/         # 前端项目
    ├── public/
    ├── src/
    │   ├── api/                   # API接口
    │   ├── components/            # 组件
    │   ├── router/                # 路由
    │   ├── store/                 # 状态管理
    │   ├── utils/                 # 工具类
    │   ├── views/                 # 页面
    │   ├── App.vue
    │   ├── main.js
    │   └── style.css
    ├── index.html
    ├── package.json
    └── vite.config.js
```

## 功能模块

### 1. 用户系统
- 注册/登录
- JWT认证
- 校园身份认证
- 个人资料管理
- 信用分展示

### 2. 商品/需求信息流
- 发布闲置商品
- 发布求购需求
- 商品管理（上架/下架/删除）
- 信息流浏览

### 3. 搜索与发现
- 多维搜索（关键词、分类、价格、新旧程度）
- 智能排序

### 4. 沟通与协商
- 即时通讯（WebSocket）
- 创建订单
- 订单管理

### 5. 交易与履约
- 轻量订单系统
- 交易确认
- 订单状态管理

## 启动方式文档

为避免重复维护，Docker 与非 Docker 的启动方式已拆分为两份独立文档：

- [Docker 启动指南](docs/docker-start.md)
- [非 Docker 本地启动指南](docs/local-start.md)

说明：
- 你可以先不安装 Docker，后续按 [Docker 启动指南](docs/docker-start.md) 再安装并启动。
- 当前如果只做本地开发，可直接按 [非 Docker 本地启动指南](docs/local-start.md) 运行。

## API文档

启动后端服务后，访问 http://localhost:8080/swagger-ui.html 查看API文档

## 核心应用场景流程

### 卖家流程
认证登陆 → 拍照发布闲置 → 与买家聊天敲定 → 线下见面交易 → 确认完成 → 收获好评

### 买家流程
认证登陆 → 浏览信息流/搜索 → 发现目标 → 联系卖家 → 也可直接发布"求购" → 等待卖家联系 → 线下交易 → 确认完成 → 给予评价

## 数据库设计

主要数据表：
- `user` - 用户表
- `product` - 商品表
- `purchase_request` - 求购表
- `orders` - 订单表
- `chat_room` - 聊天室表
- `message` - 消息表
- `comment` - 评论表
- `review` - 评价表
- `user_want` - 用户想要表
- `report` - 举报表
- `announcement` - 公告表
- `verification_code` - 验证码表

## 开发计划

- [ ] Elasticsearch集成实现高级搜索
- [ ] 评价系统完善
- [ ] 举报与风控系统
- [ ] 后台管理系统
- [ ] 管理后台前端页面
- [ ] 移动端适配优化
- [ ] 图片上传功能完善
- [ ] 消息推送通知

## 许可证

MIT License
