# Spring Cloud AI Coding

基于 Spring Cloud Alibaba 的微服务架构项目，包含网关、系统管理模块和 Vue 前端。

## 技术栈

### 后端
- **JDK**: 1.8
- **Spring Boot**: 2.7.18
- **Spring Cloud**: 2021.0.8
- **Spring Cloud Alibaba**: 2021.0.5.0
- **Spring Security**: 权限控制
- **JWT**: Token 认证
- **Nacos**: 服务注册与配置中心
- **Spring Cloud Gateway**: 网关
- **Hutool**: 工具类库
- **Lombok**: 简化代码

### 前端
- **Vue**: 2.7.15
- **Vue Router**: 3.6.5
- **Vuex**: 3.6.2
- **Element UI**: 2.15.14
- **Axios**: 1.6.0
- **Vite**: 4.5.0

## 项目结构

```
spring-cloud-ai-coding/
├── common/                    # 公共模块
│   ├── src/main/java/com/springcloud/ai/common/
│   │   ├── constant/          # 常量
│   │   │   └── SecurityConstants.java
│   │   ├── result/            # 统一响应
│   │   │   ├── Result.java
│   │   │   └── ResultCode.java
│   │   └── util/              # 工具类
│   │       └── JwtUtil.java
│   └── pom.xml
├── gateway/                   # 网关模块 (端口: 8080)
│   ├── src/main/java/com/springcloud/ai/gateway/
│   │   ├── config/
│   │   │   └── CorsConfig.java
│   │   ├── filter/
│   │   │   └── AuthFilter.java
│   │   └── GatewayApplication.java
│   └── src/main/resources/
│       ├── application.yml
│       └── bootstrap.yml
├── system/                    # 系统模块 (端口: 8081)
│   ├── src/main/java/com/springcloud/ai/system/
│   │   ├── controller/
│   │   │   └── AuthController.java
│   │   ├── config/
│   │   │   └── SecurityConfig.java
│   │   ├── dto/
│   │   │   ├── LoginDTO.java
│   │   │   └── RegisterDTO.java
│   │   ├── entity/
│   │   │   └── User.java
│   │   ├── exception/
│   │   │   └── GlobalExceptionHandler.java
│   │   ├── filter/
│   │   │   └── JwtAuthenticationFilter.java
│   │   ├── repository/
│   │   │   └── UserRepository.java
│   │   ├── service/
│   │   │   ├── AuthService.java
│   │   │   └── UserService.java
│   │   ├── vo/
│   │   │   ├── LoginVO.java
│   │   │   └── UserVO.java
│   │   └── SystemApplication.java
│   └── src/main/resources/
│       ├── application.yml
│       └── bootstrap.yml
├── web/                       # Vue 前端 (端口: 3000)
│   ├── src/
│   │   ├── api/
│   │   │   └── auth.js
│   │   ├── router/
│   │   │   └── index.js
│   │   ├── store/
│   │   │   └── index.js
│   │   ├── styles/
│   │   │   └── index.scss
│   │   ├── utils/
│   │   │   └── request.js
│   │   ├── views/
│   │   │   ├── Login.vue
│   │   │   ├── Register.vue
│   │   │   └── Home.vue
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
└── pom.xml                    # 父工程
```

## 快速开始

### 环境要求
- JDK 1.8+
- Maven 3.6+
- Node.js 16+
- Nacos 2.0+ (服务注册与配置中心)

### 启动 Nacos

```bash
# Windows
startup.cmd -m standalone

# Linux/Mac
sh startup.sh -m standalone
```

Nacos 默认地址: http://localhost:8848/nacos
默认账号: nacos / nacos

### 启动后端服务

1. 编译项目

```bash
mvn clean install -DskipTests
```

2. 启动网关服务

```bash
cd gateway
mvn spring-boot:run
```

3. 启动系统服务

```bash
cd system
mvn spring-boot:run
```

### 启动前端服务

```bash
cd web
npm install
npm run dev
```

前端访问地址: http://localhost:3000

## 默认账号

- 用户名: `admin`
- 密码: `123456`

## API 接口

### 登录
- **URL**: `POST /api/system/auth/login`
- **参数**:
  ```json
  {
    "username": "admin",
    "password": "123456"
  }
  ```
- **响应**:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "token": "xxx",
      "tokenType": "Bearer",
      "expiresIn": 86400,
      "user": {
        "id": 1,
        "username": "admin",
        "nickname": "管理员",
        "email": "admin@example.com",
        "phone": "13800138000",
        "createTime": "2024-01-01T00:00:00"
      }
    }
  }
  ```

### 注册
- **URL**: `POST /api/system/auth/register`
- **参数**:
  ```json
  {
    "username": "test",
    "password": "123456",
    "nickname": "测试用户",
    "email": "test@example.com",
    "phone": "13800138001"
  }
  ```

### 获取用户信息
- **URL**: `GET /api/system/auth/userInfo`
- **Header**: `Authorization: Bearer {token}`

## 认证流程

1. 用户登录成功后，后端生成 JWT Token 并返回给前端
2. 前端将 Token 存储在 localStorage 中
3. 后续请求时，前端在 Header 中携带 `Authorization: Bearer {token}`
4. 网关 AuthFilter 对请求进行拦截，验证 Token 有效性
5. 网关将用户名通过 `X-User-Name` Header 传递给后端服务
6. 后端服务通过 JwtAuthenticationFilter 自动设置认证信息

## 服务说明

### 网关服务 (gateway)
- 端口: 8080
- 路由配置:
  - `/api/system/**` -> `lb://system` (负载均衡到 system 服务)
- 全局过滤器: AuthFilter (JWT 认证)
- 支持跨域

### 系统服务 (system)
- 端口: 8081
- 用户注册登录
- Spring Security 权限控制
- 用户信息存储在内存中
- 预置 admin 账号

## 注意事项

1. 用户信息存储在内存中，服务重启后数据会丢失
2. 默认 admin 账号密码为 `admin/123456`
3. JWT 密钥和过期时间在 SecurityConstants 中配置，生产环境请修改
4. Nacos 必须先启动，否则服务无法注册
