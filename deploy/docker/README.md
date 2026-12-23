# Smart-Mall Docker（本地开发）

**默认模式：Docker 只跑中间件 + 端口映射，前后端在宿主机本地运行。**

可选 `-FullStack` 才把前后端打进容器（演示/CI）。

## 组件清单（必装 / 可选 / 未来）

> 四阶段单体：**Docker 默认只需 MySQL + Redis**；后端与前端在本地跑。详见 `项目规划书（四阶段）.md` / `项目规划书（五阶段）.md`。

### 必装 — 日常开发缺一不可

| 组件 | 运行位置 | 地址 / 配置 | 用途 |
|------|----------|-------------|------|
| **MySQL 8** | Docker（端口映射） | `localhost:3306` | 主库：用户/商品/订单/Flyway 迁移；搜索暂用 FULLTEXT |
| **Redis 7** | Docker（端口映射） | `localhost:6379` | 见下表「Redis 分库」；认证、推荐、秒杀、客服缓存等 |
| **Spring Boot 后端** | **本地** IDE / `mvn` | `http://localhost:8080` | API、定时任务、业务逻辑 |
| **Vite 前端** | **本地** `npm run dev` | 通常 `http://localhost:5173` | 商城 / 管理端 UI |

**Redis 分库**（`application.yaml` → `redis.databases`）：

| DB | 用途 |
|----|------|
| 0 user | 用户相关缓存 |
| 1 captcha | 验证码 |
| 2 config | 系统配置 |
| 3 log | 日志类数据 |
| 4 business | 推荐缓存、矩阵分解模型、**秒杀库存** |
| 5 auth | JWT 白名单 / 登出 |
| 6 chat | AI 客服 FAQ / 会话热数据 |

**本地应用依赖（非 Docker 服务，但运行时需要）：**

| 项 | 说明 |
|----|------|
| 上传目录 | `file.upload-dir: uploads`（商品图等，本地磁盘） |
| JWT 密钥 | `classpath:keys/private.pem` / `public.pem` |
| Node / JDK / Maven | 前端与后端本地构建运行 |

### 可选 — 按功能需要启用

| 组件 | 运行位置 | 地址 / 配置 | 何时需要 | 启动方式 |
|------|----------|-------------|----------|----------|
| **Ollama** | Docker（profile `ai`） | `localhost:11434` | AI 客服 LLM 对话（FAQ 命中可不调模型） | `docker compose -f docker-compose.yml --profile ai up -d` 或 `.\scripts\up.ps1 -Profile ai` |
| **全栈容器** | Docker | 前端 `:80`，后端 `:8080` | 演示、CI、无本地 JDK/Node 环境 | `.\scripts\up.ps1 -FullStack` |
| **SMTP 邮件** | 外部服务 | `application.yaml` → `spring.mail` | 注册验证、订阅/联系表单发信 | 配置 163/QQ 等邮箱，**不进 Compose** |
| **演示种子数据** | 脚本 | — | 快速填充演示账号/商品 | `.\scripts\seed-docker-demo.ps1` |

Ollama 模型（默认 `qwen2.5:3b`）首次需拉取，例如：

```powershell
docker exec -it smart-mall-ollama ollama pull qwen2.5:3b
```

### 未来 — 五阶段 / 未接入，当前 Compose 不含

| 组件 | 规划阶段 | 预期用途 | 当前替代方案 |
|------|----------|----------|--------------|
| **RocketMQ** | 五阶段 | Saga、领域事件、秒杀削峰、行为埋点异步落库 | 同步写 MySQL；秒杀 Redis Lua |
| **Nacos** | 五阶段 | 配置中心、服务发现 | 本地 `application.yaml` |
| **Elasticsearch** | 五阶段 | 独立搜索微服务 | MySQL FULLTEXT + 联想 API |
| **API Gateway** | 五阶段 | 路由、限流、鉴权统一入口 | 单体直连 `:8080` |
| **Redisson** | 五阶段 | 分布式锁、会话粘滞 | `RedisUtil` + Lua |
| **Seata Saga** | 五阶段 | 支付/退款分布式事务 | 单体本地事务 |
| **对象存储 MinIO/OSS** | 按需 | 大规模图片/视频/HLS | 本地 `uploads/` |
| **Kafka / Flink** | 可选 | 离线数仓、复杂流计算 | 定时任务 + MySQL 报表 |

五阶段本地联调扩展见规划 **SC-DEP-09**（`docker-compose.cloud.yml`：Nacos + RocketMQ + Gateway，尚未实现）。

### 快速对照（默认开发）

| 组件 | 运行位置 | 连接地址 |
|------|----------|----------|
| MySQL | Docker → 映射 | `localhost:3306` |
| Redis | Docker → 映射 | `localhost:6379` |
| 后端 Spring Boot | **本地** | `localhost:8080` |
| 前端 Vite | **本地** | 通常 `localhost:5173` |

## 1. 启动中间件（仅 MySQL + Redis）

前后端**不要**打进容器；下面只拉起中间件并映射到本机端口。

### 1.1 直接使用 Docker Compose（不用 ps / sh 脚本）

在仓库根目录或任意位置，进入 `deploy/docker` 后执行原生命令即可（Windows PowerShell、CMD、Linux、macOS 通用）。

**首次准备 `.env`（可选，无则使用 compose 内默认值）：**

```bash
cd deploy/docker
cp .env.example .env    # Windows: copy .env.example .env
```

**启动 MySQL + Redis（后台运行）：**

```bash
docker compose -f docker-compose.yml up -d
```

**查看状态 / 健康检查：**

```bash
docker compose -f docker-compose.yml ps
docker compose -f docker-compose.yml logs -f mysql   # 按需查看日志，Ctrl+C 退出
```

启动成功后本机连接：

| 服务 | 地址 | 默认账号 |
|------|------|----------|
| MySQL | `127.0.0.1:3306` | 用户 `root`，密码见 `.env` 中 `MYSQL_ROOT_PASSWORD`（默认 `root`） |
| Redis | `127.0.0.1:6379` | 无密码 |

**可选：同时启动 Ollama（AI 客服）：**

```bash
docker compose -f docker-compose.yml --profile ai up -d
```

**停止中间件（保留数据卷）：**

```bash
docker compose -f docker-compose.yml down
```

**停止并清空 MySQL/Redis 数据（慎用）：**

```bash
docker compose -f docker-compose.yml down -v
```

> 说明：`docker-compose.yml` 为默认中间件编排；**不要**在此模式下使用 `docker-compose.fullstack.yml`（该文件会把前后端也容器化）。

### 1.2 使用脚本（快捷方式）

Windows PowerShell：

```powershell
cd deploy\docker
.\scripts\up.ps1
```

Linux/macOS：

```bash
cd deploy/docker && chmod +x scripts/*.sh && ./scripts/up.sh
```

含 AI 客服 Ollama：

```powershell
.\scripts\up.ps1 -Profile ai
# 或不用脚本：
# docker compose -f docker-compose.yml --profile ai up -d
```

## 2. 本地运行前后端

中间件就绪后，在**宿主机**启动应用（与是否使用 §1.1 脚本无关）。

### 2.1 手动启动（两个终端）

```bash
# 终端 1 — 后端
cd Smart-Mall-Backend/Smart-Mall
mvn spring-boot:run -DskipTests

# 终端 2 — 前端
cd Smart-Mall-Frontend/Smart-Mall
npm run dev
```

Windows 路径分隔符示例：

```powershell
cd Smart-Mall-Backend\Smart-Mall
mvn spring-boot:run -DskipTests
```

### 2.2 使用脚本（Windows 一键开两个窗口）

```powershell
cd deploy\docker
.\scripts\run-local.ps1
```

前端开发配置已指向本地后端：

```env
# Smart-Mall-Frontend/Smart-Mall/.env.development
VITE_API_BASE_URL=http://localhost:8080
VITE_IMG_BASE_URL=http://localhost:8080
```

后端默认 `application.yaml` 使用 `localhost:3306` / `localhost:6379`，与 Docker 端口映射一致，**无需** `spring.profiles.active=docker`（该 profile 仅全栈容器内后端使用）。

## 3. 改端口

编辑 `.env`（由 `.env.example` 复制）：

```env
MYSQL_PORT=3307   # 若改端口，需同步改 application.yaml 里 jdbc url
REDIS_PORT=6380
```

## 4. 演示数据

```powershell
.\scripts\seed-docker-demo.ps1
```

## 5. 常用命令

| 场景 | 不用脚本（docker compose） | 脚本（Windows） |
|------|---------------------------|-----------------|
| 启动中间件 | `docker compose -f docker-compose.yml up -d` | `.\scripts\up.ps1` |
| 启动 + Ollama | `docker compose -f docker-compose.yml --profile ai up -d` | `.\scripts\up.ps1 -Profile ai` |
| 停止 | `docker compose -f docker-compose.yml down` | `.\scripts\down.ps1` |
| 停止并清数据卷 | `docker compose -f docker-compose.yml down -v` | `.\scripts\down.ps1 -Volumes` |
| 查看日志 | `docker compose -f docker-compose.yml logs -f mysql` | `.\scripts\logs.ps1 -Follow mysql` |
| 全栈容器（非日常） | `docker compose -f docker-compose.fullstack.yml up -d --build` | `.\scripts\up.ps1 -FullStack` |

## 6. 架构示意

```
┌─ 宿主机 ─────────────────────────────────────┐
│  Vite :5173  ──HTTP──►  Spring Boot :8080    │
│                              │               │
│                              ▼               │
│                    localhost:3306 / :6379    │
└──────────────────────────────│───────────────┘
                               │
                    ┌──────────▼──────────┐
                    │  Docker 容器        │
                    │  mysql  redis       │
                    │  (端口映射)         │
                    └─────────────────────┘
```

## 7. 文件说明

| 文件 | 用途 |
|------|------|
| `docker-compose.yml` | **默认** MySQL + Redis（+ 可选 Ollama） |
| `docker-compose.fullstack.yml` | 可选全栈镜像 |
| `application-docker.yaml` | 仅全栈容器内后端（连服务名 mysql/redis） |

五阶段 K8s/Helm 见 `项目规划书（五阶段）.md` §4.5 SC-DEP。
