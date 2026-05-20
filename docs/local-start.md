# 非 Docker 本地启动指南

本文档说明如何在不使用 Docker 的情况下，本地启动校园二手交易平台。

## 1. 环境要求

- JDK 17+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0+
- Redis 6.0+

> Elasticsearch、MinIO 为项目依赖能力，建议也准备本地可用实例（或改配置指向已有服务）。

## 2. 初始化数据库

在项目根目录执行：

```bash
mysql -u root -p < campus-trade-backend/src/main/resources/schema.sql
```

默认数据库名为 `campus_trade`（可按需调整）。

## 3. 配置后端环境

后端已支持环境变量配置（优先于默认值）。常用变量：

- `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USERNAME` / `DB_PASSWORD`
- `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` / `REDIS_DATABASE`
- `ELASTICSEARCH_NODES`
- `MINIO_ENDPOINT` / `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` / `MINIO_BUCKET_NAME`
- `JWT_SECRET` / `JWT_EXPIRATION`
- `AI_ENABLED` / `AI_API_KEY` / `AI_MODEL` / `AI_API_URL`（填写你自己的 Codex/OpenAI 兼容代理配置，当前后端按 Responses API 调用）
- `SERVER_PORT`

推荐先在项目根目录准备 `.env` 文件（可由 `.env.example` 复制而来），后端会自动读取根目录 `.env` 与后端目录下 `.env`。

如果你不想设置环境变量，也可以直接使用默认本地值（例如 MySQL/Redis 在 localhost）。

## 4. 启动后端

```bash
cd campus-trade-backend
mvn spring-boot:run
```

后端默认地址：

- http://localhost:8081
- Swagger: http://localhost:8081/swagger-ui/index.html

如果你临时使用其他端口，例如：

```bash
SERVER_PORT=8082 mvn spring-boot:run
```

则前端代理也需要同步指向该端口。

## 5. 启动前端

新开一个终端，在项目根目录执行：

```bash
cd campus-trade-frontend
npm install
npm run dev
```

前端默认地址：

- http://localhost:3000

前端开发代理默认转发到：

- `http://localhost:8081`

如果你的后端不是跑在 8081，可在启动前端前覆盖代理目标，例如：

```bash
VITE_API_TARGET=http://localhost:8082 npm run dev
```

## 6. 本地开发说明

- 前端开发模式下，Vite 会按项目配置代理 `/api` 与 `/ws` 到本地后端。
- 如果端口冲突，请调整后端端口或前端代理目标，并保持前后端一致。
- 本地启动与 Docker 启动可以并存，建议同一时间只保留一套后端与数据库实例，避免端口冲突。
