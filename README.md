# Smart-Mall（智慧商城）

一款基于 **Vue 3 + Spring Boot 3** 构建的前后端分离全栈电商系统，集成了多路融合个性化推荐（ItemCF / UserCF / 用户画像 / 矩阵分解 / A/B 实验）、本地 AI 客服（Spring AI + Ollama + WebSocket 流式响应与 Redis 三层缓存）、三端业务闭环（用户端 / 商家端 / 管理端）以及完整的营销与订单体系。

---

## 核心特性

- **多端业务闭环**：覆盖用户端商城、商家管理端与平台管理端，三端 Token 与路由严格隔离。
- **多路融合推荐系统**：实现基于物品协同过滤、基于用户协同过滤、标签画像、矩阵分解（MF）及 A/B 曝光日志分析。
- **本地 AI 智能客服**：集成 Spring AI 与 Ollama 本地大模型，支持 WebSocket 流式推送、FAQ 命中与 Redis 多级缓存。
- **完整电商能力**：商品 SPU/SKU、品牌、秒杀/满减/拼团营销活动、优惠券核销、购物车、订单状态机、模拟支付流水、售后退款与评价系统。
- **工程化规范**：MySQL 8 + Flyway 版本化迁移 + Hibernate `validate` 校验 + Docker Compose 一键启动本地中间件。

---

## 技术栈

### 前端 (`Smart-Mall-Frontend/Smart-Mall`)
- Vue 3 (Composition API) + TypeScript + Vite 7
- Element Plus + ECharts + Pinia + Vue Router + Axios

### 后端 (`Smart-Mall-Backend/Smart-Mall`)
- Spring Boot 3.5 + Java 21 + Maven
- Spring Security + JWT (RS256) + Spring WebSocket
- MyBatis-Plus + Spring Data JPA + Flyway + MySQL 8.0 + Redis 7
- Spring AI (Ollama) + SpringDoc OpenAPI (Swagger UI)

---

## 目录结构

```text
Smart-Mall/
├── Smart-Mall-Backend/Smart-Mall/   # Spring Boot 后端工程
├── Smart-Mall-Frontend/Smart-Mall/  # Vue 3 + TS 前端工程
├── SQL/                             # 建表脚本 (schema.sql)、种子数据 (data.sql)、演示数据 (test_data.sql)
├── deploy/docker/                   # Docker Compose 本地中间件与全栈部署配置
├── scripts/                         # 数据库初始化、演示数据导入与备份脱敏 SOP
└── 项目规划&设计/                     # 系统架构、数据库设计、接口分层规范与部署文档
```

---

## 快速开始

### 1. 环境要求
- JDK 21+、Maven 3.9+
- Node.js `^20.19.0 || >=22.12.0`
- Docker Desktop（推荐用于一键启动 MySQL 8 & Redis 7）或本地安装 MySQL 8 / Redis
- （可选）Ollama（用于体验本地 AI 客服，默认模型 `qwen2.5:3b`）

### 2. 生成本地 JWT RSA 密钥对（必需）
仓库不包含真实密钥文件，首次启动后端前请在后端资源目录生成 RSA 密钥对：

```bash
mkdir -p Smart-Mall-Backend/Smart-Mall/src/main/resources/keys
cd Smart-Mall-Backend/Smart-Mall/src/main/resources/keys
openssl genpkey -algorithm RSA -out private.pem -pkeyopt rsa_keygen_bits:2048
openssl rsa -in private.pem -pubout -out public.pem
```

> 生产环境建议通过环境变量 `JWT_PRIVATE_KEY_PATH=file:/path/to/private.pem` 与 `JWT_PUBLIC_KEY_PATH=file:/path/to/public.pem` 外置挂载。

### 3. 启动中间件并初始化数据库

**方式一：Docker Compose（推荐）**
```powershell
cd deploy/docker
Copy-Item .env.example .env
.\scripts\up.ps1
```
MySQL 容器首次启动时会自动导入 `SQL/schema.sql` 和 `SQL/data.sql`。如需导入演示商品与演示账号，可执行：
```powershell
.\scripts\seed-docker-demo.ps1
```

**方式二：本地 MySQL / Redis**
```powershell
.\scripts\init-db.ps1 -User root -Password root
.\scripts\seed-test-data.ps1 -User root -Password root
```

### 4. 配置环境变量（按需）
后端 [application.yaml](Smart-Mall-Backend/Smart-Mall/src/main/resources/application.yaml) 已将敏感项抽离为环境变量，本地开发默认值可直接连接 `localhost` MySQL/Redis；如需启用邮件发送或生产部署，请配置以下环境变量（或创建本地 `application-local.yaml`，已被 `.gitignore` 忽略）：

| 环境变量 | 说明 | 默认值（仅本地开发） |
|---|---|---|
| `SPRING_DATASOURCE_URL` | MySQL JDBC 连接串 | `jdbc:mysql://localhost:3306/smart_mall?...` |
| `SPRING_DATASOURCE_USERNAME` | 数据库用户名 | `root` |
| `SPRING_DATASOURCE_PASSWORD` | 数据库密码 | `root` |
| `SPRING_DATA_REDIS_HOST` | Redis 主机 | `localhost` |
| `SPRING_DATA_REDIS_PASSWORD` | Redis 密码 | 空 |
| `MAIL_HOST` / `MAIL_PORT` | SMTP 服务器与端口 | `smtp.example.com` / `465` |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | 邮箱账号与 SMTP 授权码 | 占位值 |
| `ENCRYPT_AES_SECRET_KEY` | 32 字节 AES 加密密钥 | 开发占位密钥（**生产必改**） |
| `OLLAMA_BASE_URL` / `OLLAMA_MODEL` | Ollama 服务地址与模型 | `http://127.0.0.1:11434` / `qwen2.5:3b` |

### 5. 启动后端与前端

```bash
# 启动后端（默认端口 8080，Swagger 文档：http://localhost:8080/swagger-ui/index.html）
cd Smart-Mall-Backend/Smart-Mall
mvn spring-boot:run

# 启动前端（默认端口 5173）
cd Smart-Mall-Frontend/Smart-Mall
npm install
npm run dev
```

### 6. 演示账号（导入 `SQL/test_data.sql` 后可用）

| 角色 | 用户名 | 密码 |
|---|---|---|
| 普通用户 | `demo` | `123456` |
| 商家 | `testmerchant` | `123456` |
| 管理员 | `testadmin` | `123456` |

---

## 安全说明

- 请勿将真实密钥（`private.pem`）、邮箱授权码、生产数据库密码或未脱敏的数据库全量备份提交至代码仓库。
- 生产环境部署请务必修改默认 AES 密钥、数据库密码，并通过 `smart-mall.cors.allowed-origin-patterns` 收紧允许的跨域来源。
- 项目静态示例图片仅供学习演示使用。

---

## 维护者

- [HanZizzz](https://github.com/HanZizzz)

## License

本项目采用 [MIT License](LICENSE) 开源。
