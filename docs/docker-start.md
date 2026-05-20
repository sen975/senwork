# Docker 启动指南

本文档说明如何使用 Docker/Compose 一键启动校园二手交易平台。

## 1. 前提

你当前可以先不安装 Docker，等需要运行时再安装即可。运行本方案时需要：

- Docker Engine
- Docker Compose（`docker compose` 命令）

## 2. 已提供的 Docker 配置文件

项目根目录和子目录中已包含：

- `docker-compose.yml`
- `.env.example`
- `campus-trade-backend/Dockerfile`
- `campus-trade-backend/.dockerignore`
- `campus-trade-frontend/Dockerfile`
- `campus-trade-frontend/nginx.conf`
- `campus-trade-frontend/.dockerignore`

## 3. 服务版本（由 Compose 镜像决定）

- MySQL: `mysql:8.0`
- Redis: `redis:7-alpine`
- Elasticsearch: `docker.elastic.co/elasticsearch/elasticsearch:8.14.3`
- MinIO: `minio/minio:RELEASE.2025-02-28T09-55-16Z`

## 4. 首次启动

在项目根目录执行：

```bash
cp .env.example .env
```

如不需要自定义配置，可直接使用默认值。

构建并启动全部服务：

```bash
docker compose up -d --build
```

启动服务包括：

- `frontend`
- `backend`
- `mysql`
- `redis`
- `elasticsearch`
- `minio`

## 5. 访问地址

- 前端：http://localhost:3000
- 后端：http://localhost:8080
- Swagger：http://localhost:8080/swagger-ui/index.html
- Elasticsearch：http://localhost:9200
- MinIO API：http://localhost:9000
- MinIO Console：http://localhost:9001

## 6. 常用命令

查看服务状态：

```bash
docker compose ps
```

查看日志：

```bash
docker compose logs -f backend
docker compose logs -f frontend
docker compose logs -f mysql
```

停止服务：

```bash
docker compose down
```

停止并删除数据卷（会清空 MySQL/Redis/ES/MinIO 数据）：

```bash
docker compose down -v
```

## 7. 说明

- MySQL 会自动执行 `campus-trade-backend/src/main/resources/schema.sql` 初始化表结构。
- 前端通过 Nginx 反向代理 `/api` 与 `/ws` 到后端容器，无需改前端请求地址。
- 后端配置已支持环境变量，容器内通过 `mysql/redis/elasticsearch/minio` 服务名互联。
