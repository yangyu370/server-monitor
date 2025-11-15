# Monitor-JWT 系统监控平台

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.5-brightgreen)
![Vue](https://img.shields.io/badge/Vue-3.3.4-green)
![License](https://img.shields.io/badge/License-MIT-blue)

一个基于 Spring Boot 3 + Vue 3 的分布式服务器监控系统，支持实时监控、SSH 终端、历史数据查询等功能。

[功能特性](#功能特性) • [技术栈](#技术栈) • [快速开始](#快速开始) • [部署指南](#部署指南) • [架构说明](#架构说明)

</div>

---

## 📋 目录

- [功能特性](#功能特性)
- [系统架构](#系统架构)
- [技术栈](#技术栈)
- [快速开始](#快速开始)
- [部署指南](#部署指南)
- [配置说明](#配置说明)
- [API 文档](#api-文档)
- [开发指南](#开发指南)
- [常见问题](#常见问题)
- [更新日志](#更新日志)
- [贡献指南](#贡献指南)
- [许可证](#许可证)

---

## ✨ 功能特性

### 核心功能

- 🖥️ **实时监控**：监控服务器 CPU、内存、磁盘、网络等运行状态
- 📊 **历史数据**：基于 InfluxDB 存储历史监控数据，支持时间序列查询
- 🔐 **JWT 认证**：基于 JWT 的用户认证和授权机制
- 👥 **多用户管理**：支持管理员和子账户，权限精细化控制
- 🖱️ **SSH 终端**：Web 端直接连接服务器 SSH，支持完整的终端交互
- 📧 **邮件通知**：支持邮件验证码、告警通知等功能
- 🔄 **自动注册**：客户端通过 Token 自动注册到监控中心
- 📱 **响应式设计**：前端适配多种设备，支持移动端访问

### 监控指标

- **系统信息**：操作系统、主机名、系统版本、CPU 型号等
- **CPU 监控**：CPU 使用率、核心数、频率等
- **内存监控**：内存总量、已用内存、可用内存、使用率等
- **磁盘监控**：磁盘容量、已用空间、IO 读写速度等
- **网络监控**：网络流量、上传/下载速度、网络延迟等

---

## 🏗️ 系统架构

本项目采用前后端分离架构，包含三个主要模块：

```
monitor-jwt/
├── monitor-server/     # 后端服务 - 监控中心
├── monitor-client/     # 客户端代理 - 被监控端
└── monitor-web/        # 前端应用 - 可视化界面
```

### 架构图

```
┌─────────────────┐
│   Monitor Web   │  Vue 3 + Element Plus
│   (前端界面)     │  
└────────┬────────┘
         │ HTTP/WebSocket
         ▼
┌─────────────────┐
│ Monitor Server  │  Spring Boot 3 + JWT + WebSocket
│  (监控中心)      │  MySQL + Redis + InfluxDB + RabbitMQ
└────────┬────────┘
         │ HTTP
         ▼
┌─────────────────┐
│ Monitor Client  │  Spring Boot 3 + Quartz + OSHI
│  (客户端代理)    │  定时采集系统信息
└─────────────────┘
```

---

## 🔧 技术栈

### 后端技术 (Monitor Server)

| 技术                  | 版本      | 说明                          |
|---------------------|---------|------------------------------|
| Spring Boot         | 3.4.5   | 核心框架                       |
| Spring Security     | -       | 安全认证框架                    |
| MyBatis Plus        | 3.5.7   | ORM 框架                      |
| MySQL               | 8.x     | 关系型数据库                    |
| Redis               | -       | 缓存和限流                      |
| InfluxDB            | 2.x     | 时序数据库，存储监控数据           |
| RabbitMQ            | -       | 消息队列，处理邮件发送等异步任务     |
| JWT                 | 4.3.0   | 用户认证 Token                 |
| WebSocket           | -       | SSH 终端实时通信                |
| JSch                | 0.1.55  | SSH 连接库                     |
| Swagger/OpenAPI     | 2.1.0   | API 文档                      |
| FastJSON2           | 2.0.25  | JSON 处理                     |

### 客户端技术 (Monitor Client)

| 技术                | 版本     | 说明                 |
|-------------------|--------|---------------------|
| Spring Boot       | 3.4.5  | 核心框架              |
| Quartz            | -      | 定时任务调度           |
| OSHI              | 6.4.0  | 系统硬件信息采集       |
| FastJSON2         | 2.0.51 | JSON 处理            |

### 前端技术 (Monitor Web)

| 技术               | 版本      | 说明                 |
|------------------|---------|---------------------|
| Vue              | 3.3.4   | 前端框架              |
| Vue Router       | 4.2.4   | 路由管理              |
| Pinia            | 3.0.4   | 状态管理              |
| Element Plus     | 2.3.9   | UI 组件库             |
| ECharts          | 6.0.0   | 数据可视化图表         |
| Axios            | 1.4.0   | HTTP 客户端           |
| Xterm.js         | 5.3.0   | 终端模拟器            |
| Vite             | 4.4.6   | 构建工具              |

---

## 🚀 快速开始

### 环境要求

- **JDK**: 17+
- **Node.js**: 16+
- **MySQL**: 8.0+
- **Redis**: 5.0+
- **InfluxDB**: 2.x
- **RabbitMQ**: 3.x
- **Maven**: 3.6+

### 1. 克隆项目

```bash
git clone <repository-url>
cd monitor-jwt
```

### 2. 数据库配置

#### 创建 MySQL 数据库

```sql
CREATE DATABASE monitor_server CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

导入数据库结构（需要准备 SQL 文件）

#### 配置 InfluxDB

```bash
# 启动 InfluxDB
docker run -d -p 8086:8086 \
  -e DOCKER_INFLUXDB_INIT_MODE=setup \
  -e DOCKER_INFLUXDB_INIT_USERNAME=admin \
  -e DOCKER_INFLUXDB_INIT_PASSWORD=12345678 \
  -e DOCKER_INFLUXDB_INIT_ORG=monitor \
  -e DOCKER_INFLUXDB_INIT_BUCKET=monitor \
  influxdb:2
```

### 3. 启动后端服务

#### 修改配置文件

编辑 `monitor-server/src/main/resources/application-dev.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/monitor_server
    username: root
    password: your_password
  
  influx:
    url: http://localhost:8086
    user: admin
    password: 12345678
  
  rabbitmq:
    addresses: localhost
    username: admin
    password: admin
  
  mail:
    host: smtp.163.com
    username: your_email@163.com
    password: your_email_password
```

#### 启动服务

```bash
cd monitor-server
mvn clean package
java -jar target/monitor-server-0.0.1-SNAPSHOT.jar
```

服务将在 `http://localhost:8080` 启动

### 4. 启动前端应用

```bash
cd monitor-web
npm install
npm run dev
```

前端将在 `http://localhost:5173` 启动

### 5. 部署客户端

在需要被监控的服务器上：

```bash
cd monitor-client
mvn clean package
java -jar target/monitor-client-0.0.1-SNAPSHOT.jar
```

修改 `monitor-client/src/main/resources/application.yml` 配置：

```yaml
server:
  port: 8081

monitor:
  server:
    url: http://your-monitor-server:8080
    token: <从服务端获取的注册Token>
```

---

## 📦 部署指南

### Docker 部署（推荐）

#### 1. 使用 Docker Compose

创建 `docker-compose.yml`：

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: 12345678
      MYSQL_DATABASE: monitor_server
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql

  redis:
    image: redis:latest
    ports:
      - "6379:6379"

  influxdb:
    image: influxdb:2
    environment:
      DOCKER_INFLUXDB_INIT_MODE: setup
      DOCKER_INFLUXDB_INIT_USERNAME: admin
      DOCKER_INFLUXDB_INIT_PASSWORD: 12345678
      DOCKER_INFLUXDB_INIT_ORG: monitor
      DOCKER_INFLUXDB_INIT_BUCKET: monitor
    ports:
      - "8086:8086"
    volumes:
      - influxdb-data:/var/lib/influxdb2

  rabbitmq:
    image: rabbitmq:3-management
    environment:
      RABBITMQ_DEFAULT_USER: admin
      RABBITMQ_DEFAULT_PASS: admin
    ports:
      - "5672:5672"
      - "15672:15672"

  monitor-server:
    build: ./monitor-server
    ports:
      - "8080:8080"
    depends_on:
      - mysql
      - redis
      - influxdb
      - rabbitmq
    environment:
      SPRING_PROFILES_ACTIVE: prod

  monitor-web:
    build: ./monitor-web
    ports:
      - "80:80"
    depends_on:
      - monitor-server

volumes:
  mysql-data:
  influxdb-data:
```

#### 2. 启动服务

```bash
docker-compose up -d
```

### 生产环境部署

#### 后端服务

```bash
# 打包
cd monitor-server
mvn clean package -Pprod

# 启动（推荐使用 systemd 或 supervisor 管理）
nohup java -jar target/monitor-server-0.0.1-SNAPSHOT.jar \
  --spring.profiles.active=prod > server.log 2>&1 &
```

#### 前端应用

```bash
# 打包
cd monitor-web
npm run build

# 使用 Nginx 部署
# 将 dist 目录内容复制到 Nginx 的 html 目录
```

Nginx 配置示例：

```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    location / {
        root /usr/share/nginx/html;
        try_files $uri $uri/ /index.html;
    }
    
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
    
    location /terminal {
        proxy_pass http://localhost:8080;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
    }
}
```

---

## ⚙️ 配置说明

### 服务端配置

#### JWT 配置

```yaml
spring:
  security:
    jwt:
      key: 'your_secret_key'      # JWT 密钥
      expire: 72                   # Token 过期时间（小时）
      limit:
        base: 10                   # 基础限流
        upgrade: 300               # 升级限流
        frequency: 30              # 频率限制
```

#### 邮件配置

```yaml
spring:
  mail:
    host: smtp.163.com             # SMTP 服务器
    username: your_email@163.com   # 邮箱账号
    password: your_password        # 邮箱授权码
```

#### 限流配置

```yaml
spring:
  web:
    flow:
      period: 5                    # 时间窗口（秒）
      limit: 100                   # 最大请求数
      block: 30                    # 封禁时间（秒）
```

### 客户端配置

编辑 `config/server.json`：

```json
{
  "host": "http://your-monitor-server:8080",
  "token": "your_register_token"
}
```

---

## 📚 API 文档

启动服务后，访问 Swagger 文档：

```
http://localhost:8080/swagger-ui.html
```

详细 API 文档请查看：[API_DOCUMENTATION.md](./API_DOCUMENTATION.md)

---

## 💻 开发指南

### 项目结构

#### Monitor Server

```
monitor-server/
├── src/main/java/com/example/
│   ├── config/              # 配置类
│   │   ├── SecurityConfiguration.java
│   │   ├── WebSocketConfiguration.java
│   │   └── ...
│   ├── controller/          # 控制器
│   │   ├── AuthorizeController.java
│   │   ├── MonitorController.java
│   │   └── ...
│   ├── entity/              # 实体类
│   │   ├── dto/             # 数据传输对象
│   │   └── vo/              # 视图对象
│   ├── filter/              # 过滤器
│   ├── mapper/              # MyBatis Mapper
│   ├── service/             # 服务层
│   ├── utils/               # 工具类
│   └── websocket/           # WebSocket 处理
└── src/main/resources/
    ├── application.yml
    ├── application-dev.yml
    └── application-prod.yml
```

#### Monitor Client

```
monitor-client/
├── src/main/java/com/example/
│   ├── config/              # 配置类
│   ├── entity/              # 实体类
│   ├── task/                # 定时任务
│   └── utils/               # 工具类
└── src/main/resources/
    └── application.yml
```

#### Monitor Web

```
monitor-web/
├── src/
│   ├── assets/              # 静态资源
│   ├── component/           # 组件
│   ├── echarts/             # ECharts 配置
│   ├── net/                 # 网络请求
│   ├── router/              # 路由配置
│   ├── store/               # 状态管理
│   ├── tools/               # 工具函数
│   ├── views/               # 页面视图
│   ├── App.vue
│   └── main.js
└── vite.config.js
```

### 开发环境启动

1. **后端开发**：使用 IDEA 打开项目，启动 `MonitorServerApplication`
2. **前端开发**：`npm run dev` 启动开发服务器
3. **客户端开发**：启动 `MonitorClientApplication`

### 代码规范

- 遵循阿里巴巴 Java 开发手册
- 使用 Lombok 简化代码
- 统一使用 RestBean 封装响应
- 异常统一处理
- 使用 Swagger 注解标注 API

---

## 🔍 常见问题

### 1. 客户端无法连接服务端

**解决方案**：
- 检查 `config/server.json` 中的服务端地址是否正确
- 确认服务端防火墙已开放相应端口
- 验证注册 Token 是否正确

### 2. WebSocket 连接失败

**解决方案**：
- 检查 Nginx 是否正确配置 WebSocket 代理
- 确认防火墙允许 WebSocket 连接
- 查看浏览器控制台错误信息

### 3. InfluxDB 数据查询失败

**解决方案**：
- 确认 InfluxDB 服务正常运行
- 检查 bucket 和 organization 配置是否正确
- 验证访问 Token 是否有效

### 4. 邮件发送失败

**解决方案**：
- 确认邮箱 SMTP 服务已开启
- 使用授权码而非登录密码
- 检查防火墙是否拦截 SMTP 端口

---

## 📝 更新日志

### v1.0.0 (2025-11-15)

- ✨ 首次发布
- ✨ 实现基础监控功能
- ✨ 实现 SSH Web 终端
- ✨ 实现用户认证和权限管理
- ✨ 实现历史数据查询

---

## 🤝 贡献指南

欢迎贡献代码！请遵循以下步骤：

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 提交 Pull Request

---

## 📄 许可证

本项目采用 MIT 许可证。详见 [LICENSE](LICENSE) 文件。

---

## 👥 联系方式

如有问题或建议，欢迎提交 Issue 或 Pull Request。

---

<div align="center">

**[⬆ 回到顶部](#monitor-jwt-系统监控平台)**

Made with ❤️ by 养鱼

</div>

