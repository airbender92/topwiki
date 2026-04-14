# TopWiki IAM - 统一身份认证与权限管理平台实施方案

## Context

本项目旨在搭建一个**统一身份认证与权限管理平台**，作为多个子项目的基础支撑壳系统。项目目录 `d:/wybD/Codes/topWiki` 当前为空，需要从零开始搭建。当前阶段**先实现核心认证功能**（后端认证服务 + 前端登录/布局骨架），后续再扩展用户管理、角色权限、微前端集成等模块。

## 技术选型

| 层级 | 技术 |
|------|------|
| 前端 | Vue3 + TypeScript + Vite + Element Plus |
| 微前端 | qiankun（后续阶段实现） |
| 后端 | Java Spring Boot 3.x |
| 数据库 | MongoDB |
| API 规范 | RESTful API |
| 认证方案 | JWT 双 Token（accessToken 30min + refreshToken 7d） |
| 部署 | Docker + docker-compose |

## 项目目录结构

```
topWiki/
├── .gitignore
├── docker-compose.yml                 # MongoDB + 后端 + 前端编排
│
├── backend/                           # Spring Boot 后端
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/topwiki/iam/
│       ├── TopWikiIamApplication.java
│       ├── config/
│       │   ├── SecurityConfig.java
│       │   ├── MongoConfig.java
│       │   └── CorsConfig.java
│       ├── security/jwt/
│       │   ├── JwtTokenProvider.java
│       │   ├── JwtAuthenticationFilter.java
│       │   └── JwtProperties.java
│       ├── security/
│       │   ├── UserDetailsServiceImpl.java
│       │   └── SecurityUtils.java
│       ├── controller/
│       │   └── AuthController.java
│       ├── service/
│       │   └── AuthService.java
│       ├── repository/
│       │   ├── UserRepository.java
│       │   └── TokenBlacklistRepository.java
│       ├── model/
│       │   ├── entity/
│       │   │   ├── User.java
│       │   │   ├── Role.java
│       │   │   └── TokenBlacklist.java
│       │   ├── dto/request/
│       │   │   ├── LoginRequest.java
│       │   │   ├── RegisterRequest.java
│       │   │   └── RefreshTokenRequest.java
│       │   ├── dto/response/
│       │   │   ├── TokenResponse.java
│       │   │   ├── UserInfoResponse.java
│       │   │   └── ApiResponse.java
│       │   └── enums/
│       │       └── UserStatus.java
│       ├── exception/
│       │   ├── GlobalExceptionHandler.java
│       │   ├── BusinessException.java
│       │   └── ErrorCode.java
│       └── resources/
│           ├── application.yml
│           └── application-dev.yml
│
├── frontend/main-app/                 # Vue3 前端主应用
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── package.json
│   ├── vite.config.ts
│   ├── tsconfig.json
│   ├── index.html
│   └── src/
│       ├── main.ts
│       ├── App.vue
│       ├── router/
│       │   ├── index.ts
│       │   └── guard.ts
│       ├── store/
│       │   ├── index.ts
│       │   └── modules/
│       │       ├── user.ts
│       │       └── auth.ts
│       ├── api/
│       │   ├── request.ts
│       │   └── auth.ts
│       ├── views/
│       │   ├── login/LoginView.vue
│       │   └── dashboard/DashboardView.vue
│       ├── layout/
│       │   ├── MainLayout.vue
│       │   └── components/
│       │       ├── Sidebar.vue
│       │       └── Navbar.vue
│       ├── utils/
│       │   └── token.ts
│       ├── styles/
│       │   ├── variables.scss
│       │   └── global.scss
│       └── types/
│           ├── user.d.ts
│           └── auth.d.ts
│
└── scripts/
    └── init-mongo.js                  # MongoDB 初始化（索引 + 种子数据）
```

## 数据库设计（当前阶段涉及的集合）

### users 集合

```json
{
  "_id":            "ObjectId",
  "username":       "String (UNIQUE)",
  "email":          "String (UNIQUE)",
  "passwordHash":   "String (BCrypt)",
  "nickname":       "String",
  "avatar":         "String",
  "status":         "ACTIVE | DISABLED | LOCKED",
  "roleIds":        ["ObjectId"],
  "lastLoginAt":    "Date",
  "lastLoginIp":    "String",
  "loginFailCount": "Number",
  "createdAt":      "Date",
  "updatedAt":      "Date"
}
// 索引: { username: 1 } UNIQUE, { email: 1 } UNIQUE
```

### roles 集合

```json
{
  "_id":            "ObjectId",
  "code":           "String (UNIQUE)",
  "name":           "String",
  "description":    "String",
  "permissionIds":  ["ObjectId"],
  "isSystem":       "Boolean",
  "createdAt":      "Date",
  "updatedAt":      "Date"
}
```

### token_blacklist 集合

```json
{
  "_id":       "ObjectId",
  "jti":       "String (UNIQUE)",
  "userId":    "ObjectId",
  "tokenType": "ACCESS | REFRESH",
  "reason":    "LOGOUT | FORCE_LOGOUT | PASSWORD_CHANGE",
  "expireAt":  "Date"
}
// 索引: { jti: 1 } UNIQUE, { expireAt: 1 } TTL(expireAfterSeconds: 0)
```

## 认证流程设计

### JWT 双 Token 机制

| Token | 有效期 | 用途 |
|-------|--------|------|
| accessToken | 30 分钟 | API 请求鉴权，Payload 含 userId + roles |
| refreshToken | 7 天 | 刷新 accessToken，采用 Rotation 策略 |

### 登录流程
1. 前端 POST `/api/auth/login` 发送 username + password
2. 后端验证密码（BCrypt），检查账号状态
3. 生成 accessToken + refreshToken，返回前端
4. 前端存储 Token 到 localStorage，调用 `/api/auth/me` 获取用户信息
5. 路由守卫根据用户信息跳转 Dashboard

### Token 无感刷新（前端 Axios 拦截器）
1. 收到 401 响应 -> 检查是否正在刷新
2. 未在刷新 -> 调用 `/api/auth/refresh`，用请求队列暂存并发请求
3. 刷新成功 -> 更新 Token，重试队列中的所有请求
4. 刷新失败 -> 清除 Token，跳转登录页

### 登出流程
1. 前端 POST `/api/auth/logout`
2. 后端将 accessToken 和 refreshToken 的 jti 加入黑名单
3. 前端清除 localStorage 和 Pinia 状态，跳转登录页

## 后端 API 接口（当前阶段）

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | `/api/auth/register` | 用户注册 | 无 |
| POST | `/api/auth/login` | 用户登录 | 无 |
| POST | `/api/auth/refresh` | 刷新 Token | 无（携带 refreshToken） |
| POST | `/api/auth/logout` | 用户登出 | 需认证 |
| GET  | `/api/auth/me` | 获取当前用户信息 | 需认证 |

### 统一响应体

```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "timestamp": 1713000000000
}
```

## 前端路由守卫逻辑

```
路由跳转 beforeEach
├── 白名单路径（/login）-> 直接放行
├── 无 accessToken -> 跳转 /login
└── 有 accessToken
    ├── 已有 userInfo -> 放行
    └── 无 userInfo -> 调用 /api/auth/me
        ├── 成功 -> 缓存信息，放行
        └── 401 -> 尝试 refresh -> 失败跳 /login
```

## 实施步骤（当前阶段 - 核心认证功能）

### Step 1: 初始化项目骨架
- 创建 Monorepo 目录结构
- 编写 `.gitignore`
- 编写 `docker-compose.yml`（MongoDB 服务）

### Step 2: 后端 Spring Boot 搭建
- 生成 `pom.xml` 含所有依赖（spring-boot-starter-web, spring-boot-starter-security, spring-boot-starter-data-mongodb, jjwt, lombok, springdoc-openapi, spring-boot-starter-validation）
- 创建启动类 `TopWikiIamApplication.java`
- 配置 `application.yml` + `application-dev.yml`（MongoDB 连接、JWT 参数、服务端口 8080）
- 实现 `CorsConfig.java`（允许前端 localhost:5173）
- 实现 `MongoConfig.java`

### Step 3: 数据模型与仓库
- 实现 Entity: `User.java`, `Role.java`, `TokenBlacklist.java`
- 实现 Enum: `UserStatus.java`
- 实现 Repository: `UserRepository.java`, `TokenBlacklistRepository.java`
- 实现 DTO: `LoginRequest`, `RegisterRequest`, `RefreshTokenRequest`, `TokenResponse`, `UserInfoResponse`, `ApiResponse`

### Step 4: JWT 安全组件
- 实现 `JwtProperties.java`（从 application.yml 读取配置）
- 实现 `JwtTokenProvider.java`（双 Token 生成、验证、刷新、黑名单校验）
- 实现 `JwtAuthenticationFilter.java`（请求拦截、Token 解析、SecurityContext 注入）
- 实现 `UserDetailsServiceImpl.java`
- 实现 `SecurityConfig.java`（过滤链配置、白名单、无状态 Session）
- 实现 `SecurityUtils.java`（获取当前用户工具）

### Step 5: 认证 API
- 实现 `AuthService.java`（注册、登录、刷新、登出、获取用户信息）
- 实现 `AuthController.java`（5 个端点）
- 实现 `GlobalExceptionHandler.java` + `BusinessException.java` + `ErrorCode.java`

### Step 6: 前端项目搭建
- 使用 Vite 创建 Vue3 + TypeScript 项目
- 安装依赖: vue-router, pinia, axios, element-plus, sass
- 配置 `vite.config.ts`（代理 `/api` 到后端 8080）
- 配置 TypeScript 类型定义

### Step 7: 前端核心功能
- 实现 `utils/token.ts`（Token 读写 localStorage）
- 实现 `api/request.ts`（Axios 封装 + Token 拦截器 + 无感刷新队列）
- 实现 `api/auth.ts`（认证相关 API 调用）
- 实现 Pinia store: `auth.ts`（Token 状态）, `user.ts`（用户信息状态）
- 实现路由: `router/index.ts` + `router/guard.ts`（路由守卫）

### Step 8: 前端页面
- 实现 `views/login/LoginView.vue`（登录/注册表单，Element Plus 组件）
- 实现 `layout/MainLayout.vue`（侧边栏 + 顶栏 + 内容区布局）
- 实现 `layout/components/Sidebar.vue` + `Navbar.vue`
- 实现 `views/dashboard/DashboardView.vue`（登录后首页）
- 实现全局样式 `styles/variables.scss` + `global.scss`

### Step 9: Docker 配置
- 编写后端 `Dockerfile`（多阶段构建）
- 编写前端 `Dockerfile` + `nginx.conf`
- 完善 `docker-compose.yml`（MongoDB + 后端 + 前端）

### Step 10: MongoDB 初始化
- 编写 `scripts/init-mongo.js`（创建索引、插入默认超级管理员、默认角色）

## 验证方案

1. **后端验证**: 启动 Spring Boot，使用 Swagger UI (`/swagger-ui.html`) 或 curl 测试所有 5 个认证 API
2. **前端验证**: 启动 Vite dev server，测试完整登录 -> Dashboard -> 登出流程
3. **Token 刷新验证**: 将 accessToken 有效期临时改为 1 分钟，验证无感刷新机制
4. **Docker 验证**: `docker-compose up` 一键启动，验证容器化部署
5. **安全验证**: 测试无 Token 访问受保护接口返回 401，已登出 Token 返回 401

## 后续扩展方向（不在当前阶段）
- 用户管理 CRUD（UserController + 前端页面）
- 角色管理 CRUD + 权限分配
- 权限/菜单管理（树形结构）
- 动态路由 + 按钮级权限（v-permission 指令）
- qiankun 微前端集成 + 子应用示例
- 项目管理 + 子应用动态加载
