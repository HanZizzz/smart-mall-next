# Smart-Mall 项目部署文档（CentOS 7.6）

## 1. 文档说明

本文基于当前仓库实际代码与配置整理，目标是给出可直接执行的 CentOS 7.6 部署流程。

核验范围：
- 后端：Smart-Mall-Backend/Smart-Mall
- 前端：Smart-Mall-Frontend/Smart-Mall
- 数据库脚本：SQL 目录

## 2. 项目现状（已核验）

### 2.1 架构与运行要求
- 前后端分离架构。
- 后端：Spring Boot 3.5.4，JDK 21，Maven 构建，默认端口 8080。
- 前端：Vue 3 + Vite + TypeScript，Node 版本要求 `^20.19.0 || >=22.12.0`。
- 前端生产环境接口地址来自 `.env.production` 的 `VITE_API_BASE_URL`。

### 2.2 后端依赖与关键约束
- MySQL：`application.yaml` 使用 MySQL8 方言。
- Redis：登录注册、Token 白名单流程依赖 Redis。
- JWT 密钥：
  - 配置要求 `jwt.private-key-path=classpath:keys/private.pem`。
  - 仓库中有 `public.pem`，无 `private.pem`（且 `.gitignore` 忽略私钥）。
  - 不补齐私钥会导致后端启动失败。

### 2.3 静态资源与上传目录
- 后端配置 `file.upload-dir: uploads`。
- `/uploads/**` 映射到 `file:uploads/`（相对后端工作目录）。
- 需要保证后端工作目录固定且 `uploads` 持久化。

### 2.4 AI/Ollama 现状
- 代码中未检索到 `spring.ai` 或 `ollama` 的业务调用配置。
- 仅在 `pom.xml` 中看到 Spring AI BOM 声明。
- 本文按商城核心功能部署，不把 Ollama 作为启动前置条件。

### 2.5 仓库脚本现状
- 未发现 Dockerfile、docker-compose、nginx.conf、systemd 服务文件。
- 数据库脚本：
  - `SQL/schema.sql`
  - `SQL/data.sql`
  - `SQL/test_data.sql`（可选演示数据）

## 3. 部署拓扑

建议拓扑：
- Nginx：托管前端 dist 并反向代理后端 API。
- Java 进程：运行后端 Jar（8080）。
- MySQL 8.0：业务库 `smart_mall`。
- Redis：单实例（6379）。

## 4. 环境安装与基础配置（CentOS 7.6）

以下步骤在全新或最小化 CentOS 7.6 服务器执行。

### 4.1 基础工具与目录

```bash
sudo yum -y update
sudo yum -y install wget curl git unzip tar vim lsof net-tools firewalld

sudo mkdir -p /opt/smart-mall/{backend,frontend,logs,data/uploads,packages}
```

### 4.2 安装 JDK 21（亚马逊 Corretto ）

说明：CentOS 7 推荐直接使用亚马逊官方的 Corretto JDK 21，一键配置环境变量。

```bash
# 1. 导入亚马逊 GPG 密钥并配置 Yum 源
sudo rpm --import https://yum.corretto.aws/corretto.key
sudo curl -L -o /etc/yum.repos.d/corretto.repo https://yum.corretto.aws/corretto.repo

# 2. 安装 JDK 21 (devel 包含完整开发工具)
sudo yum install -y java-21-amazon-corretto-devel

# 3. 创建统一软件目录与软链接（适配后续所有脚本和系统服务项）
sudo mkdir -p /usr/local/java
sudo ln -sfn /usr/lib/jvm/java-21-amazon-corretto /usr/local/java/jdk21

# 4. 配置环境变量
sudo tee /etc/profile.d/java21.sh >/dev/null <<'EOF'
export JAVA_HOME=/usr/local/java/jdk21
export PATH=$JAVA_HOME/bin:$PATH
EOF

# 5. 生效并验证
source /etc/profile.d/java21.sh
java -version
```

### 4.3 安装 Maven 3.9+（暂定本地打包）

建议放在 /opt/smart-mall/packages 中下载解压，然后配置阿里云镜像。

```bash
cd /opt/smart-mall/packages
# 下载推荐版本并解压（前提是已下载好 apache-maven-3.9.9-bin.tar.gz）
sudo tar -xzf apache-maven-3.9.9-bin.tar.gz -C /usr/local
# 建立软连接方便后续版本升级
sudo ln -sfn /usr/local/apache-maven-3.9.9 /usr/local/maven

# 配置环境
sudo tee /etc/profile.d/maven.sh >/dev/null <<'EOF'
export MAVEN_HOME=/usr/local/maven
export PATH=$MAVEN_HOME/bin:$PATH
EOF

# 使环境生效
source /etc/profile.d/maven.sh
mvn -v

# 写入阿里云镜像配置提升依赖下载速度
sudo mkdir -p /usr/local/maven/repository
sudo tee /usr/local/maven/conf/settings.xml >/dev/null <<'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<settings xmlns="http://maven.apache.org/SETTINGS/1.2.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.2.0 https://maven.apache.org/xsd/settings-1.2.0.xsd">
  <localRepository>/usr/local/maven/repository</localRepository>
  <mirrors>
    <mirror>
      <id>aliyunmaven</id>
      <mirrorOf>central</mirrorOf>
      <url>https://maven.aliyun.com/repository/public</url>
    </mirror>
  </mirrors>
</settings>
EOF
```

### 4.4 安装 Node.js 20.19+（本地打包：因 CentOS 7.6 GLIBC 过低）

**重点警告**：Node.js 20 编译依赖 `GLIBC_2.28`，但 CentOS 7.6 默认只支持到 `GLIBC_2.17`。如果在 CentOS 7 服务器上直接运行 Node 20 打包会提示 `version GLIBC_2.28 not found` 报出致命异常。

**最稳妥的解决方案**：在您本地开发者电脑上直接运行 `npm install` 和 `npm run build`，最后仅将生成的 `dist` 目录文件夹上传到服务器（参见第 8 节说明）。

### 4.5 安装并配置 MySQL 8.0

```bash
sudo yum -y remove mariadb-libs
sudo rpm -Uvh https://dev.mysql.com/get/mysql80-community-release-el7-11.noarch.rpm
sudo yum -y install mysql-community-server

sudo systemctl enable mysqld
sudo systemctl start mysqld
sudo systemctl status mysqld
```

首次初始化密码：

```bash
sudo grep 'temporary password' /var/log/mysqld.log
mysql -uroot -p
```

在 MySQL 中执行（示例）：

```sql
ALTER USER 'root'@'localhost' IDENTIFIED BY 'Root_Strong_Password_ChangeMe!';
CREATE DATABASE IF NOT EXISTS smart_mall DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 新建用户并赋予 smart_mall 库的所有权限
CREATE USER 'smart_mall'@'%' IDENTIFIED BY 'SmartMall_Db_Password_ChangeMe!';
GRANT ALL PRIVILEGES ON smart_mall.* TO 'smart_mall'@'%';
FLUSH PRIVILEGES;
```

### 4.6 安装并配置 Redis

```bash
sudo yum -y install epel-release
sudo yum -y install redis

sudo sed -i 's/^bind .*/bind 127.0.0.1/' /etc/redis.conf
sudo sed -i 's/^protected-mode .*/protected-mode yes/' /etc/redis.conf
# 按需启用密码（设置强密码）
# sudo sed -i 's/^# requirepass .*/requirepass Redis_Strong_Password_ChangeMe!/' /etc/redis.conf

sudo systemctl enable redis
sudo systemctl start redis
sudo systemctl status redis
redis-cli ping
```

### 4.7 安装并配置 Nginx

```bash
sudo yum -y install nginx
sudo systemctl enable nginx
sudo systemctl start nginx
sudo systemctl status nginx
```

### 4.8 防火墙与时区（建议）

```bash
sudo systemctl enable firewalld
sudo systemctl start firewalld

sudo firewall-cmd --permanent --add-service=http
sudo firewall-cmd --permanent --add-service=https
sudo firewall-cmd --permanent --add-service=ssh
sudo firewall-cmd --reload

sudo timedatectl set-timezone Asia/Shanghai
timedatectl
```

## 5. 系统层（CentOS）用户与权限管理

目标：应用进程不使用 root，目录权限最小化，服务账号隔离。

### 5.1 创建部署用户

```bash
sudo groupadd --system smartmall
sudo useradd --system --gid smartmall --home-dir /opt/smart-mall --shell /sbin/nologin smartmall
```

### 5.2 设置目录归属与最小权限

```bash
sudo chown -R smartmall:smartmall /opt/smart-mall

sudo find /opt/smart-mall -type d -exec chmod 750 {} \;
sudo find /opt/smart-mall -type f -exec chmod 640 {} \;

sudo chmod 750 /opt/smart-mall/logs /opt/smart-mall/data /opt/smart-mall/data/uploads
```

### 5.3 JWT 密钥权限控制

```bash
sudo chown smartmall:smartmall /opt/smart-mall/backend/src/main/resources/keys/private.pem
sudo chmod 600 /opt/smart-mall/backend/src/main/resources/keys/private.pem

sudo chown smartmall:smartmall /opt/smart-mall/backend/src/main/resources/keys/public.pem
sudo chmod 644 /opt/smart-mall/backend/src/main/resources/keys/public.pem
```

### 5.4 数据库与 Redis 账号隔离（暂不用）

MySQL 应用账号（示例）：

```sql
CREATE USER 'smartmall_app'@'127.0.0.1' IDENTIFIED BY 'App_Db_Strong_Password_ChangeMe!';
GRANT ALL PRIVILEGES ON smart_mall.* TO 'smartmall_app'@'127.0.0.1';
FLUSH PRIVILEGES;
```

Redis：若启用了 `requirepass`，请同步更新后端 `spring.data.redis.password`。

### 5.5 SSH 最小暴露（建议）

- 建议关闭 root 远程登录（`PermitRootLogin no`）。
- 8080 仅内网可达或仅本机回环，由 Nginx 反代。

## 6. 数据库初始化

### 6.1 导入结构与基础数据（推荐）

```bash
mysql -uroot -p < /path/to/SQL/schema.sql
mysql -uroot -p smart_mall < /path/to/SQL/data.sql
```

### 6.2 初始化后必改项

`SQL/data.sql` 里 `path_param` 默认为 `http://localhost:8080/`，上线后请改为真实可访问地址。

## 7. 后端部署（Spring Boot）

### 7.1 上传运行包 (JAR) 与初始化静态存储目录

因为我们在 5.1 章节要求后端进程必须以安全的 `smartmall` 低权账号运行，所以在初次部署时，务必先由 root 账号帮忙把上传照片需要的空目录创建好，并移交好所属权限。否则应用在收到上传请求时会因 “Permission denied” 无法建立新照片而报错！

```bash
# 1. 帮后端把存放图片的文件夹建好
sudo mkdir -p /opt/smart-mall/backend/uploads/avatar
sudo mkdir -p /opt/smart-mall/backend/uploads/icon
sudo mkdir -p /opt/smart-mall/backend/uploads/image

# 2. 把整个上传文件夹的所有权移交给 Java 进程即将运行所属的用户
sudo chown -R smartmall:smartmall /opt/smart-mall/backend/uploads

# 3. 赐予文件夹读写权限（尤其确保 Nginx/外界能读，Java 能写能建）
sudo chmod -R 755 /opt/smart-mall/backend/uploads
```

完成资源目录保障后：
1. 在本地环境（包含 `pom.xml` 的目录）执行打包：`mvn clean package -DskipTests`
2. 找到本地生成的 `target/Smart-Mall-0.0.1-SNAPSHOT.jar`
3. 将此 JAR 包直接上传至服务器的 `/opt/smart-mall/backend/` 目录下。

### 7.2 JWT 密钥处理

配置 JWT 有两种方式（选择其一即可）：

**方案A：本地打包内置（最简单，服务器无需操作）**
如果在本地打包前，已在本地 `src/main/resources/keys/` 目录下生成了 `private.pem` 和 `public.pem`，则密钥会直接随代码打入 JAR 包内。**在服务器上可直接跳过生成密钥的步骤。**

**方案B：服务器外挂（推荐的生产规范）**
为了安全隔离代码与密钥，本地打出的 JAR 若不含私钥，请在服务器创建目录并生成：

```bash
sudo mkdir -p /opt/smart-mall/backend/keys
cd /opt/smart-mall/backend/keys
sudo openssl genrsa -out private.pem 2048
sudo openssl rsa -in private.pem -pubout -out public.pem
sudo chown -R smartmall:smartmall /opt/smart-mall/backend/keys
sudo chmod 600 /opt/smart-mall/backend/keys/private.pem
```

### 7.3 外置生产配置文件 (application-prod.yml)

由于是打包好直接上传的 JAR，不便直接修改 JAR 内的源码配置。推荐在服务器级通过 `application-prod.yml` 覆盖。此文件需至少配置原 `application.yaml` 中要求配置的敏感项：

创建并编辑 `/opt/smart-mall/backend/application-prod.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/smart_mall?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: smart_mall
    password: SmartMall_Db_Password_ChangeMe!
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      password: 
  mail:
    username: 您的邮箱账号
    password: 您的邮箱授权码

encrypt:
  aes:
    secret-key: 您的32位随机字符串 # 必需
```

### 7.4 启动后端（临时测试）

```bash
cd /opt/smart-mall/backend

# 若采取方案A（本地已打入密钥），按此启动：
nohup java -jar Smart-Mall-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod > /opt/smart-mall/logs/backend.out 2>&1 &

# 若采取方案B（外置挂载生成密钥），按此启动：
nohup java -jar Smart-Mall-0.0.1-SNAPSHOT.jar \
  --spring.profiles.active=prod \
  --jwt.private-key-path=file:/opt/smart-mall/backend/keys/private.pem \
  --jwt.public-key-path=file:/opt/smart-mall/backend/keys/public.pem \
  > /opt/smart-mall/logs/backend.out 2>&1 &
```

## 8. 前端部署（Vue + Vite）

### 8.1 配置生产环境变量

编辑 `Smart-Mall-Frontend/Smart-Mall/.env.production`：

```env
VITE_API_BASE_URL=https://你的后端域名或网关地址
```

### 8.2 本地构建并发布

在本地完成构建更为便捷，尤其当服务器资源有限或不想安装 Node 环境时。

1. 在本地的前端目录执行 `npm install`。
2. 执行 `npm run build`，生成的产物会存放在 `dist/` 文件夹中。
3. 将 `dist/` 文件夹内的直接产物全量上传到服务器。

```bash
# 在服务器上确保存放前端资源的目录已创建
sudo mkdir -p /usr/share/nginx/smart-mall
# 请使用 SFTP/SCP 工具将本地 dist 目录中的文件全部上传到上述的 /usr/share/nginx/smart-mall 目录中
```

## 9. Nginx 配置与避坑指南

### 9.1 生成前端代理配置
> **避坑提示**：如果手动在终端输出配置的话，千万不要在 `$uri` 等 Nginx 变量前带有转义反斜杠 `\$uri`，这会使 Nginx 将其解析为不存在的文件名，进而引发无限内部重定向循环 (`rewrite or internal redirection cycle` ) 报错。

```nginx
sudo tee /etc/nginx/conf.d/smart-mall.conf >/dev/null <<'EOF'
server {
    # 变更为 default_server 防止通过公网 IP 访问时跳至 Nginx 系统默认无用页
    listen 80 default_server;
    server_name _;

    # 前端静态文件（必须确保沿途有权限）
    root /opt/smart-mall/frontend/dist;
    index index.html;

    # 前端路由刷新不404
    location / {
        try_files $uri $uri/ /index.html;
    }

    # 后端接口代理 /api/xxx → 转发给 Java 后端
    location /api/ {
        proxy_pass http://127.0.0.1:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
EOF
```

### 9.2 清理默认 80 端口冲突
CentOS 的 Nginx 默认安装后，`/etc/nginx/nginx.conf` 里自带了一个兜底的 `server { listen 80; ... }` 块。如果不修改或注释掉它，你的自定义配置会被覆盖生效不了。

```bash
# 使用 vim 编辑主配置文件
sudo vim /etc/nginx/nginx.conf
# 找到大约第 38-57 行的 server {...} 块，将里面的 listen 80 default_server; 
# 行首加上 # 号注释掉，或者改为 listen 8088; 错开端口
```

### 9.3 目录权限一键打通 (解决 403 报错)

如果测试发现 Nginx 错误日志中出现 `stat() ... failed (13: Permission denied)` 必须执行以下权限打通和隔离操作，确保文件归属于 `nginx` 用户，且 Nginx 拥有穿越 `/opt` 的 `x` 权限：

```bash
# 1. 临时关闭 SELinux（若立刻生效则是 SELinux 拦截，需要改 /etc/selinux/config 永久关闭）
sudo setenforce 0

# 2. 赋予 Nginx 沿途所有的穿越权限（否则即使是最底层给 777 也依然 403）
sudo chmod a+x /opt
sudo chmod a+x /opt/smart-mall
sudo chmod a+x /opt/smart-mall/frontend

# 3. 为前端网页目录赋读取权限，并设为 nginx 组
sudo chmod -R 755 /opt/smart-mall/frontend/dist
sudo chown -R nginx:nginx /opt/smart-mall/frontend/dist
```

### 9.4 校验并重启生效

```bash
# 校验整个 Nginx 配置有无语法错误
sudo nginx -t
# 重启以应用端口及权限等调整
sudo systemctl restart nginx
```



## 10. systemd 托管后端（推荐）

> **权限与角色说明**：创建 systemd 服务文件必须要系统最高权限（`sudo` 或 `root`），但为了服务器的安全隔离，在此服务配置中，我们通过 `User=smartmall` 和 `Group=smartmall` 强制要求该 Java 后端程序以低权限的专用子账户运行，防止被意外利用提权。

在终端执行以下命令（使用 `sudo tee` 一键写入配置文件）：

```bash
sudo tee /etc/systemd/system/smart-mall-backend.service >/dev/null <<'EOF'
[Unit]
Description=Smart Mall Backend
After=network.target

[Service]
Type=simple
User=smartmall
Group=smartmall
WorkingDirectory=/opt/smart-mall/backend

# 
ExecStart=/usr/lib/jvm/java-21-amazon-corretto/bin/java -jar /opt/smart-mall/backend/Smart-Mall-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod --spring.config.location=file:/opt/smart-mall/backend/application.yaml

Restart=always
RestartSec=5

[Install]
WantedBy=multi-user.target
EOF
```

```bash
sudo systemctl daemon-reload
sudo systemctl enable smart-mall-backend
sudo systemctl restart smart-mall-backend
sudo systemctl status smart-mall-backend
```

## 11. 验收清单

### 11.1 运行状态验收

```bash
ss -lntp | grep -E '80|8080|3306|6379'
```

```bash
curl -I http://127.0.0.1:8080/swagger-ui/index.html
curl -I http://127.0.0.1:8080/v3/api-docs
curl -I http://127.0.0.1/
```

### 11.2 系统权限验收

```bash
ps -ef | grep Smart-Mall-0.0.1-SNAPSHOT.jar | grep -v grep
ls -l /opt/smart-mall/backend/src/main/resources/keys/private.pem
namei -l /opt/smart-mall/data/uploads
namei -l /opt/smart-mall/logs
```

### 11.4 常见运维与日志查看排错命令

部署完成后，日常运维最主要的工作就是看日志了，以下是你最常用的几个日志命令集合，请保存好：

#### 1. 查看后端 Java (Spring Boot) 实时运行日志
```bash
# 实时滚动查看最新的 100 行日志（按 Ctrl+C 退出），最用来盯接口报错
sudo journalctl -u smart-mall-backend -f -n 100

# 翻阅所有的历史报错日志
sudo journalctl -u smart-mall-backend --since "1 hour ago"
```
*(因为我们使用了 systemd 托管，所以不需要去什么 `nohup.out` 里找，所有的标准输出控制台日志全部被收集在了 journalctl 中)*

#### 2. 查看 Nginx 访问与代理错误日志
如果前端页面刷新出 502、403，或者静态资源丢了，来这里看：
```bash
# 实时查看 Nginx 错误抛出（如权限被拦截、连不上 8080）
sudo tail -f /var/log/nginx/error.log

# 实时查看所有用户的网页访问流水（谁在什么时候访问了什么资源）
sudo tail -f /var/log/nginx/access.log
```

#### 3. 查看系统级与其他中间件健康状态
```bash
# 看 MySQL 数据库有没有挂掉或者内部死锁
sudo systemctl status mysqld

# 看 Redis 日志
sudo journalctl -u redis -f
```

## 12. 已知风险与注意事项

- 必须提供 `private.pem`，否则后端无法启动。
- `application.yaml` 中敏感项（邮件账号、AES 密钥）建议迁移到环境变量或独立配置文件。
- 上传目录当前为本地文件系统，后续多机部署需改造为对象存储或共享存储。
- `.env.production` 默认示例域名必须替换为真实地址后再构建。

## 13. 本文未覆盖内容（仓库未提供）

- Dockerfile / docker-compose
- Nginx 完整生产模板
- 已提交的 systemd 服务文件
- 专门的 `application-prod.yaml`
