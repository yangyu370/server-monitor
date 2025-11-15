# API 开发文档

## 目录

- [接口概述](#接口概述)
- [认证说明](#认证说明)
- [通用响应格式](#通用响应格式)
- [错误码说明](#错误码说明)
- [接口列表](#接口列表)
  - [认证接口](#1-认证接口)
  - [用户管理接口](#2-用户管理接口)
  - [监控管理接口](#3-监控管理接口)
  - [客户端接口](#4-客户端接口)
  - [WebSocket 接口](#5-websocket-接口)

---

## 接口概述

### 基础信息

- **服务端地址**: `http://your-domain:8080`
- **API 前缀**: `/api`
- **API 版本**: v1.0
- **数据格式**: JSON
- **字符编码**: UTF-8

### 在线文档

启动服务后，可访问 Swagger 在线文档：

```
http://localhost:8080/swagger-ui.html
```

---

## 认证说明

### JWT Token 认证

本系统使用 JWT (JSON Web Token) 进行用户认证。

#### 获取 Token

用户登录成功后，系统会返回 JWT Token，该 Token 包含在响应头中：

```
Authorization: Bearer <token>
```

#### 使用 Token

在需要认证的接口请求中，需要在请求头中携带 Token：

```http
GET /api/monitor/list HTTP/1.1
Host: your-domain:8080
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json
```

#### Token 有效期

- 默认有效期：72 小时
- Token 过期后需要重新登录

### 客户端注册 Token

客户端注册使用单独的注册 Token：

```http
GET /monitor/register HTTP/1.1
Host: your-domain:8080
Authorization: <register_token>
```

---

## 通用响应格式

### 成功响应

```json
{
  "code": 200,
  "data": {},
  "message": "请求成功"
}
```

### 失败响应

```json
{
  "code": 400,
  "data": null,
  "message": "错误信息描述"
}
```

### 响应字段说明

| 字段    | 类型   | 说明                          |
|---------|--------|-------------------------------|
| code    | int    | 状态码，200 表示成功          |
| data    | object | 响应数据，失败时为 null       |
| message | string | 响应消息，成功时为成功信息，失败时为错误描述 |

---

## 错误码说明

| 错误码 | 说明                     |
|--------|--------------------------|
| 200    | 请求成功                 |
| 400    | 请求参数错误             |
| 401    | 未授权或 Token 无效      |
| 403    | 无权限访问               |
| 404    | 资源不存在               |
| 429    | 请求过于频繁             |
| 500    | 服务器内部错误           |

---

## 接口列表

## 1. 认证接口

### 1.1 用户登录

Spring Security 默认登录接口

**接口地址**: `POST /api/auth/login`

**请求参数**:

```json
{
  "username": "admin",
  "password": "123456"
}
```

**请求参数说明**:

| 参数     | 类型   | 必填 | 说明   |
|----------|--------|------|--------|
| username | string | 是   | 用户名 |
| password | string | 是   | 密码   |

**响应示例**:

```json
{
  "code": 200,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expire": 259200
  },
  "message": "登录成功"
}
```

**响应头**:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

### 1.2 请求邮件验证码

**接口地址**: `GET /api/auth/ask-code`

**请求参数**:

| 参数  | 类型   | 必填 | 说明                           |
|-------|--------|------|--------------------------------|
| email | string | 是   | 邮箱地址                       |
| type  | string | 是   | 验证码类型：reset(重置密码) / modify(修改邮箱) |

**请求示例**:

```http
GET /api/auth/ask-code?email=user@example.com&type=reset HTTP/1.1
```

**响应示例**:

```json
{
  "code": 200,
  "data": null,
  "message": "验证码已发送"
}
```

---

### 1.3 密码重置确认

**接口地址**: `POST /api/auth/reset-confirm`

**请求参数**:

```json
{
  "email": "user@example.com",
  "code": "123456"
}
```

**请求参数说明**:

| 参数  | 类型   | 必填 | 说明       |
|-------|--------|------|------------|
| email | string | 是   | 邮箱地址   |
| code  | string | 是   | 验证码     |

**响应示例**:

```json
{
  "code": 200,
  "data": null,
  "message": "验证成功"
}
```

---

### 1.4 重置密码

**接口地址**: `POST /api/auth/reset-password`

**请求参数**:

```json
{
  "email": "user@example.com",
  "code": "123456",
  "password": "newPassword123"
}
```

**请求参数说明**:

| 参数     | 类型   | 必填 | 说明           |
|----------|--------|------|----------------|
| email    | string | 是   | 邮箱地址       |
| code     | string | 是   | 验证码         |
| password | string | 是   | 新密码         |

**响应示例**:

```json
{
  "code": 200,
  "data": null,
  "message": "密码重置成功"
}
```

---

## 2. 用户管理接口

### 2.1 修改密码

**接口地址**: `POST /api/user/change-password`

**需要认证**: 是

**请求参数**:

```json
{
  "password": "oldPassword",
  "new_password": "newPassword123"
}
```

**请求参数说明**:

| 参数         | 类型   | 必填 | 说明   |
|--------------|--------|------|--------|
| password     | string | 是   | 原密码 |
| new_password | string | 是   | 新密码 |

**响应示例**:

```json
{
  "code": 200,
  "data": null,
  "message": "密码修改成功"
}
```

---

### 2.2 修改邮箱

**接口地址**: `POST /api/user/modify-email`

**需要认证**: 是

**请求参数**:

```json
{
  "email": "newemail@example.com",
  "code": "123456"
}
```

**请求参数说明**:

| 参数  | 类型   | 必填 | 说明       |
|-------|--------|------|------------|
| email | string | 是   | 新邮箱地址 |
| code  | string | 是   | 验证码     |

**响应示例**:

```json
{
  "code": 200,
  "data": null,
  "message": "邮箱修改成功"
}
```

---

### 2.3 创建子账户

**接口地址**: `POST /api/user/sub/create`

**需要认证**: 是（仅管理员）

**请求参数**:

```json
{
  "username": "subuser",
  "email": "subuser@example.com",
  "password": "password123",
  "clients": [1, 2, 3]
}
```

**请求参数说明**:

| 参数     | 类型     | 必填 | 说明                       |
|----------|----------|------|----------------------------|
| username | string   | 是   | 用户名                     |
| email    | string   | 是   | 邮箱                       |
| password | string   | 是   | 密码                       |
| clients  | array    | 是   | 可访问的客户端 ID 列表     |

**响应示例**:

```json
{
  "code": 200,
  "data": null,
  "message": "子账户创建成功"
}
```

---

### 2.4 删除子账户

**接口地址**: `GET /api/user/sub/delete`

**需要认证**: 是（仅管理员）

**请求参数**:

| 参数 | 类型 | 必填 | 说明           |
|------|------|------|----------------|
| uid  | int  | 是   | 要删除的用户ID |

**请求示例**:

```http
GET /api/user/sub/delete?uid=5 HTTP/1.1
```

**响应示例**:

```json
{
  "code": 200,
  "data": null,
  "message": "删除成功"
}
```

---

### 2.5 子账户列表

**接口地址**: `GET /api/user/sub/list`

**需要认证**: 是（仅管理员）

**响应示例**:

```json
{
  "code": 200,
  "data": [
    {
      "id": 2,
      "username": "subuser1",
      "email": "subuser1@example.com",
      "clients": [1, 2, 3]
    },
    {
      "id": 3,
      "username": "subuser2",
      "email": "subuser2@example.com",
      "clients": [4, 5]
    }
  ],
  "message": "查询成功"
}
```

---

## 3. 监控管理接口

### 3.1 获取客户端列表

**接口地址**: `GET /api/monitor/list`

**需要认证**: 是

**响应示例**:

```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "name": "服务器-001",
      "location": "北京",
      "osName": "Ubuntu 22.04",
      "osVersion": "22.04.3 LTS",
      "ip": "192.168.1.100",
      "cpuName": "Intel Core i7-9700",
      "cpuCore": 8,
      "memory": 16384,
      "disk": 512000,
      "online": true,
      "networkUpload": 1024.5,
      "networkDownload": 2048.3,
      "cpuUsage": 45.2,
      "memoryUsage": 68.5,
      "diskUsage": 55.8
    }
  ],
  "message": "查询成功"
}
```

**响应字段说明**:

| 字段            | 类型    | 说明                    |
|-----------------|---------|-------------------------|
| id              | int     | 客户端 ID               |
| name            | string  | 客户端名称              |
| location        | string  | 所在位置                |
| osName          | string  | 操作系统名称            |
| osVersion       | string  | 操作系统版本            |
| ip              | string  | IP 地址                 |
| cpuName         | string  | CPU 型号                |
| cpuCore         | int     | CPU 核心数              |
| memory          | int     | 内存大小 (MB)           |
| disk            | int     | 磁盘大小 (MB)           |
| online          | boolean | 是否在线                |
| networkUpload   | double  | 网络上传速度 (KB/s)     |
| networkDownload | double  | 网络下载速度 (KB/s)     |
| cpuUsage        | double  | CPU 使用率 (%)          |
| memoryUsage     | double  | 内存使用率 (%)          |
| diskUsage       | double  | 磁盘使用率 (%)          |

---

### 3.2 获取简单客户端列表

**接口地址**: `GET /api/monitor/simple-list`

**需要认证**: 是（仅管理员）

**响应示例**:

```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "name": "服务器-001"
    },
    {
      "id": 2,
      "name": "服务器-002"
    }
  ],
  "message": "查询成功"
}
```

---

### 3.3 重命名客户端

**接口地址**: `POST /api/monitor/rename`

**需要认证**: 是

**请求参数**:

```json
{
  "id": 1,
  "name": "新服务器名称"
}
```

**请求参数说明**:

| 参数 | 类型   | 必填 | 说明          |
|------|--------|------|---------------|
| id   | int    | 是   | 客户端 ID     |
| name | string | 是   | 新的客户端名称 |

**响应示例**:

```json
{
  "code": 200,
  "data": null,
  "message": "重命名成功"
}
```

---

### 3.4 修改节点位置

**接口地址**: `POST /api/monitor/node`

**需要认证**: 是

**请求参数**:

```json
{
  "id": 1,
  "node": "上海"
}
```

**请求参数说明**:

| 参数 | 类型   | 必填 | 说明       |
|------|--------|------|------------|
| id   | int    | 是   | 客户端 ID  |
| node | string | 是   | 新的位置   |

**响应示例**:

```json
{
  "code": 200,
  "data": null,
  "message": "修改成功"
}
```

---

### 3.5 获取客户端详情

**接口地址**: `GET /api/monitor/details`

**需要认证**: 是

**请求参数**:

| 参数     | 类型 | 必填 | 说明       |
|----------|------|------|------------|
| clientId | int  | 是   | 客户端 ID  |

**请求示例**:

```http
GET /api/monitor/details?clientId=1 HTTP/1.1
```

**响应示例**:

```json
{
  "code": 200,
  "data": {
    "id": 1,
    "name": "服务器-001",
    "location": "北京",
    "ip": "192.168.1.100",
    "osName": "Ubuntu",
    "osVersion": "22.04.3 LTS",
    "online": true,
    "cpuName": "Intel Core i7-9700",
    "cpuCore": 8,
    "cpuFrequency": 3.0,
    "memory": 16384,
    "memoryUsed": 11245,
    "disk": 512000,
    "diskUsed": 285696,
    "networkUpload": 1024.5,
    "networkDownload": 2048.3
  },
  "message": "查询成功"
}
```

---

### 3.6 获取运行时历史数据

**接口地址**: `GET /api/monitor/runtime-history`

**需要认证**: 是

**请求参数**:

| 参数     | 类型 | 必填 | 说明       |
|----------|------|------|------------|
| clientId | int  | 是   | 客户端 ID  |

**请求示例**:

```http
GET /api/monitor/runtime-history?clientId=1 HTTP/1.1
```

**响应示例**:

```json
{
  "code": 200,
  "data": {
    "disk": [
      {
        "timestamp": "2024-11-15T10:00:00Z",
        "value": 55.8
      },
      {
        "timestamp": "2024-11-15T10:05:00Z",
        "value": 56.2
      }
    ],
    "memory": [
      {
        "timestamp": "2024-11-15T10:00:00Z",
        "value": 68.5
      },
      {
        "timestamp": "2024-11-15T10:05:00Z",
        "value": 69.1
      }
    ],
    "cpu": [
      {
        "timestamp": "2024-11-15T10:00:00Z",
        "value": 45.2
      },
      {
        "timestamp": "2024-11-15T10:05:00Z",
        "value": 47.3
      }
    ]
  },
  "message": "查询成功"
}
```

---

### 3.7 获取实时运行数据

**接口地址**: `GET /api/monitor/runtime-now`

**需要认证**: 是

**请求参数**:

| 参数     | 类型 | 必填 | 说明       |
|----------|------|------|------------|
| clientId | int  | 是   | 客户端 ID  |

**请求示例**:

```http
GET /api/monitor/runtime-now?clientId=1 HTTP/1.1
```

**响应示例**:

```json
{
  "code": 200,
  "data": {
    "timestamp": 1700036400000,
    "cpuUsage": 45.2,
    "memoryUsage": 68.5,
    "diskUsage": 55.8,
    "networkUpload": 1024.5,
    "networkDownload": 2048.3,
    "diskRead": 512.3,
    "diskWrite": 768.9
  },
  "message": "查询成功"
}
```

---

### 3.8 生成注册 Token

**接口地址**: `GET /api/monitor/register`

**需要认证**: 是（仅管理员）

**响应示例**:

```json
{
  "code": 200,
  "data": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpZCI6MX0.abcd1234",
  "message": "Token 生成成功"
}
```

---

### 3.9 删除客户端

**接口地址**: `GET /api/monitor/delete`

**需要认证**: 是（仅管理员）

**请求参数**:

| 参数     | 类型 | 必填 | 说明       |
|----------|------|------|------------|
| clientId | int  | 是   | 客户端 ID  |

**请求示例**:

```http
GET /api/monitor/delete?clientId=1 HTTP/1.1
```

**响应示例**:

```json
{
  "code": 200,
  "data": null,
  "message": "删除成功"
}
```

---

### 3.10 保存 SSH 连接配置

**接口地址**: `POST /api/monitor/ssh-save`

**需要认证**: 是

**请求参数**:

```json
{
  "id": 1,
  "ip": "192.168.1.100",
  "port": 22,
  "username": "root",
  "password": "password123"
}
```

**请求参数说明**:

| 参数     | 类型   | 必填 | 说明          |
|----------|--------|------|---------------|
| id       | int    | 是   | 客户端 ID     |
| ip       | string | 是   | SSH 服务器地址 |
| port     | int    | 是   | SSH 端口      |
| username | string | 是   | SSH 用户名    |
| password | string | 是   | SSH 密码      |

**响应示例**:

```json
{
  "code": 200,
  "data": null,
  "message": "SSH 配置保存成功"
}
```

---

### 3.11 获取 SSH 配置

**接口地址**: `GET /api/monitor/ssh`

**需要认证**: 是

**请求参数**:

| 参数     | 类型 | 必填 | 说明       |
|----------|------|------|------------|
| clientId | int  | 是   | 客户端 ID  |

**请求示例**:

```http
GET /api/monitor/ssh?clientId=1 HTTP/1.1
```

**响应示例**:

```json
{
  "code": 200,
  "data": {
    "ip": "192.168.1.100",
    "port": 22,
    "username": "root"
  },
  "message": "查询成功"
}
```

---

## 4. 客户端接口

### 4.1 客户端注册

**接口地址**: `GET /monitor/register`

**需要认证**: 是（使用注册 Token）

**请求头**:

```
Authorization: <register_token>
```

**响应示例**:

```json
{
  "code": 200,
  "data": null,
  "message": "注册成功"
}
```

---

### 4.2 上报客户端详情

**接口地址**: `POST /monitor/detail`

**需要认证**: 是（使用客户端 Token）

**请求参数**:

```json
{
  "osName": "Ubuntu",
  "osVersion": "22.04.3 LTS",
  "cpuName": "Intel Core i7-9700",
  "cpuCore": 8,
  "memory": 16384,
  "disk": 512000,
  "ip": "192.168.1.100"
}
```

**请求参数说明**:

| 参数      | 类型   | 必填 | 说明               |
|-----------|--------|------|--------------------|
| osName    | string | 是   | 操作系统名称       |
| osVersion | string | 是   | 操作系统版本       |
| cpuName   | string | 是   | CPU 型号           |
| cpuCore   | int    | 是   | CPU 核心数         |
| memory    | long   | 是   | 内存大小 (MB)      |
| disk      | long   | 是   | 磁盘大小 (MB)      |
| ip        | string | 是   | IP 地址            |

**响应示例**:

```json
{
  "code": 200,
  "data": null,
  "message": "上报成功"
}
```

---

### 4.3 上报运行时数据

**接口地址**: `POST /monitor/runtime`

**需要认证**: 是（使用客户端 Token）

**请求参数**:

```json
{
  "timestamp": 1700036400000,
  "cpuUsage": 45.2,
  "memoryUsage": 68.5,
  "diskUsage": 55.8,
  "networkUpload": 1024.5,
  "networkDownload": 2048.3,
  "diskRead": 512.3,
  "diskWrite": 768.9
}
```

**请求参数说明**:

| 参数            | 类型   | 必填 | 说明                |
|-----------------|--------|------|---------------------|
| timestamp       | long   | 是   | 时间戳 (毫秒)       |
| cpuUsage        | double | 是   | CPU 使用率 (%)      |
| memoryUsage     | double | 是   | 内存使用率 (%)      |
| diskUsage       | double | 是   | 磁盘使用率 (%)      |
| networkUpload   | double | 是   | 网络上传速度 (KB/s) |
| networkDownload | double | 是   | 网络下载速度 (KB/s) |
| diskRead        | double | 是   | 磁盘读取速度 (KB/s) |
| diskWrite       | double | 是   | 磁盘写入速度 (KB/s) |

**响应示例**:

```json
{
  "code": 200,
  "data": null,
  "message": "上报成功"
}
```

---

## 5. WebSocket 接口

### 5.1 SSH 终端连接

**WebSocket 地址**: `ws://your-domain:8080/terminal/{clientId}`

**需要认证**: 是（使用 JWT Token）

#### 连接建立

```javascript
const token = 'your_jwt_token';
const clientId = 1;
const ws = new WebSocket(`ws://your-domain:8080/terminal/${clientId}?token=${token}`);

ws.onopen = function() {
    console.log('WebSocket 连接已建立');
};

ws.onmessage = function(event) {
    // 接收服务器返回的终端输出
    console.log('收到消息:', event.data);
};

ws.onerror = function(error) {
    console.error('WebSocket 错误:', error);
};

ws.onclose = function(event) {
    console.log('WebSocket 连接已关闭');
};
```

#### 发送命令

```javascript
// 发送终端命令
ws.send('ls -la\n');
```

#### 关闭连接

```javascript
ws.close();
```

#### 错误码

| 错误码 | 说明                                |
|--------|-------------------------------------|
| 1003   | 无法识别此主机                      |
| 1011   | 登录 SSH 失败，用户名或密码错误     |
| 1011   | 连接被拒绝，可能是没有启动 SSH 服务 |

---

## 附录

### A. 限流说明

系统实现了多层限流机制：

1. **全局限流**：
   - 时间窗口：5 秒
   - 最大请求数：100 次
   - 封禁时间：30 秒

2. **接口级限流**：
   - JWT 生成：基础 10 次/小时，升级 300 次/小时
   - 验证码发送：60 秒间隔

### B. 安全建议

1. **生产环境配置**：
   - 修改默认 JWT 密钥
   - 使用 HTTPS 加密传输
   - 配置防火墙规则
   - 定期更新依赖版本

2. **密码策略**：
   - 密码长度至少 8 位
   - 包含大小写字母、数字
   - 定期修改密码

3. **Token 管理**：
   - 妥善保管注册 Token
   - Token 泄露后及时重新生成
   - 定期检查客户端注册记录

### C. 性能优化

1. **数据库优化**：
   - 为常用查询字段添加索引
   - 定期清理过期数据
   - 使用连接池管理数据库连接

2. **缓存策略**：
   - Redis 缓存热点数据
   - 合理设置缓存过期时间
   - 使用缓存预热

3. **监控数据**：
   - InfluxDB 数据保留策略
   - 定期归档历史数据
   - 监控数据采集频率优化

---

## 联系我们

如有 API 使用问题，欢迎提交 Issue 或联系开发团队。

**文档版本**: v1.0  
**最后更新**: 2025-11-15

