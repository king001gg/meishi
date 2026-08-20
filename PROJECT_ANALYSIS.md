# Delicious网站（delicious）— 项目结构分析报告

> 分析日期：2026-07-17

---

## 1. 项目概览

**delicious**（日语「美食」）是一个**全栈美食菜谱分享社区网站**。用户可以浏览、搜索、发布菜谱，进行点赞和收藏互动；后台管理员可以管理用户、菜谱、分类、食材等数据。前端以「桂林山水」为主题视觉风格。

| 维度 | 技术选型 |
|------|----------|
| **前端框架** | Vue 3.4 + Vite 5.4 |
| **UI 组件库** | Element Plus 2.8 |
| **状态管理** | Pinia 2.2 |
| **路由** | Vue Router 4.4 |
| **HTTP 客户端** | Axios 1.7 |
| **图表** | ECharts 5.5 |
| **后端框架** | Spring Boot 3.2.7 (Java 17) |
| **ORM** | MyBatis-Plus 3.5.7 |
| **数据库（开发）** | H2 (MySQL 兼容模式，文件存储) |
| **数据库（生产）** | MySQL |
| **认证** | JWT (jjwt 0.12.6) |
| **密码加密** | BCrypt (spring-security-crypto) |
| **工具库** | Hutool 5.8, Lombok 1.18, Thumbnailator 0.4 |
| **构建工具** | 前端 Vite / 后端 Maven Wrapper |

---

## 2. 完整目录结构

```
E:\delicious/
│
├── .idea/                                   # JetBrains IDE 配置 (IntelliJ IDEA 2025.3.3)
│   ├── .gitignore                           # IDE 忽略规则
│   ├── delicious.iml                           # 模块定义
│   ├── misc.xml                             # JDK 配置 (Java 25)
│   ├── modules.xml                          # 模块注册
│   ├── workspace.xml                        # 工作区状态
│   ├── claudeCodeEditorTabs.xml             # Claude Code 插件会话
│   └── MarsCodeWorkspaceAppSettings.xml     # MarsCode 插件设置
│
├── backend/                                 # ═══ 后端 (Spring Boot) ═══
│   ├── pom.xml                              # Maven 项目定义
│   ├── mvnw / mvnw.cmd                      # Maven Wrapper
│   ├── package-lock.json                    # (残留空文件，可清理)
│   ├── .mvn/wrapper/maven-wrapper.properties
│   ├── data/delicious.mv.db                    # H2 数据库文件 (~运行中生成)
│   ├── uploads/                             # 用户上传图片
│   │   ├── 3bba7226f8c946a68617a6ae4c56f9c4.jpg
│   │   ├── 7cd208ae5f944281a23c553d4920275b.png
│   │   └── ce2e8b33a2224da2b5cffa90a31284cd.png
│   │
│   └── src/main/
│       ├── java/com/delicious/
│       │   ├── MeishiApplication.java       # ★ Spring Boot 启动入口
│       │   ├── common/                      # 通用层
│       │   │   ├── Result.java              # 统一 API 响应体 {code, msg, data}
│       │   │   ├── PageResult.java           # 分页响应体
│       │   │   ├── BusinessException.java    # 业务异常
│       │   │   └── GlobalExceptionHandler.java # 全局异常处理
│       │   ├── config/                      # 配置层
│       │   │   ├── WebConfig.java           # CORS + 静态资源 + JWT 拦截器
│       │   │   ├── JwtConfig.java           # JWT 生成/验证工具
│       │   │   ├── JwtInterceptor.java      # JWT 请求拦截器
│       │   │   ├── MyBatisPlusConfig.java   # 分页插件配置
│       │   │   └── JacksonConfig.java       # Long→String 序列化
│       │   ├── controller/                  # 控制器层 (8 个)
│       │   │   ├── AuthController.java      # 登录/注册
│       │   │   ├── RecipeController.java    # 菜谱 CRUD + 搜索
│       │   │   ├── CategoryController.java  # 分类管理
│       │   │   ├── IngredientController.java # 食材管理
│       │   │   ├── FavoriteController.java  # 收藏
│       │   │   ├── LikeController.java      # 点赞
│       │   │   ├── FileController.java      # 文件上传
│       │   │   └── StatController.java      # 统计 (Dashboard)
│       │   ├── dto/                         # 数据传输对象
│       │   │   ├── LoginDTO.java
│       │   │   ├── RegisterDTO.java
│       │   │   ├── RecipeDTO.java
│       │   │   └── RecipeQueryDTO.java
│       │   ├── entity/                      # 实体类 (7 个)
│       │   │   ├── User.java
│       │   │   ├── Category.java
│       │   │   ├── Recipe.java
│       │   │   ├── Ingredient.java
│       │   │   ├── RecipeIngredient.java    # 多对多关联表
│       │   │   ├── Favorite.java
│       │   │   └── Like.java
│       │   ├── mapper/                      # MyBatis-Plus Mapper 接口 (7 个)
│       │   └── service/                     # 服务接口 + 实现
│       │       ├── *Service.java            # 8 个接口
│       │       └── impl/*ServiceImpl.java   # 8 个实现
│       │
│       └── resources/
│           ├── application.yml              # 主配置 (端口/Jackson/MyBatis/JWT/上传)
│           ├── application-dev.yml          # 开发环境 (H2)
│           ├── application-prod.yml         # 生产环境 (MySQL)
│           └── db/
│               ├── schema-h2.sql            # H2 DDL + 种子数据
│               └── init.sql                 # MySQL DDL
│
└── frontend/                                # ═══ 前端 (Vue 3 + Vite) ═══
    ├── index.html                           # ★ HTML 入口 (lang=zh-CN)
    ├── package.json                         # 依赖与脚本
    ├── vite.config.js                       # Vite 配置 (代理 + 别名)
    ├── node_modules/                        # (已排除)
    └── src/
        ├── main.js                          # ★ Vue 应用入口
        ├── App.vue                          # ★ 根组件 (路由过渡 + 全局样式)
        ├── api/                             # API 请求模块 (8 个)
        │   ├── request.js                   # Axios 实例 (拦截器/Token/错误处理)
        │   ├── auth.js                      # 登录/注册
        │   ├── recipe.js                    # 菜谱
        │   ├── category.js                  # 分类
        │   ├── ingredient.js                # 食材
        │   ├── favorite.js                  # 收藏
        │   ├── like.js                      # 点赞
        │   └── user.js                      # 用户
        ├── router/index.js                  # ★ 路由表 + 守卫
        ├── stores/                          # Pinia 状态管理
        │   ├── app.js                       # 全局加载状态
        │   └── user.js                      # 用户认证状态 (token/user/localStorage)
        ├── utils/index.js                   # 工具函数 (格式化/难度映射)
        ├── assets/styles/guilin.css         # 「桂林山水」主题 CSS 变量
        ├── components/                      # 可复用组件
        │   ├── ImageUpload.vue              # 图片上传
        │   ├── RecipeCard.vue               # 菜谱卡片
        │   └── layout/                      # 布局组件
        │       ├── AppHeader.vue            # 前台头部导航
        │       ├── AppFooter.vue            # 前台页脚
        │       ├── AdminLayout.vue          # 后台管理布局
        │       └── AdminSidebar.vue         # 后台侧边栏
        └── views/                           # 页面组件
            ├── Home.vue                     # 首页
            ├── Login.vue                    # 登录
            ├── Register.vue                 # 注册
            ├── RecipeDetail.vue             # 菜谱详情
            ├── Search.vue                   # 搜索
            ├── Publish.vue                  # 发布/编辑菜谱
            ├── Profile.vue                  # 个人中心
            ├── NotFound.vue                 # 404
            └── admin/                       # 后台管理页
                ├── Dashboard.vue            # 数据看板 (ECharts)
                ├── RecipeManage.vue         # 菜谱管理
                ├── IngredientManage.vue     # 食材管理
                ├── CategoryManage.vue       # 分类管理
                └── UserManage.vue           # 用户管理
```

### 文件统计

| 扩展名 | 数量 | 说明 |
|--------|------|------|
| `.java` | 53 | 后端源码 |
| `.vue` | 20 | 前端 SFC 组件 |
| `.js` | 14 | 前端 JS |
| `.xml` | 6 | Maven/IDE 配置 |
| `.yml` | 3 | Spring Boot 环境配置 |
| `.json` | 3 | package.json × 2, package-lock.json |
| `.sql` | 2 | 数据库 DDL |
| `.css` | 1 | 主题样式 |
| `.html` | 1 | 前端入口 |
| **合计** | **~112** | (不含 node_modules / target) |

---

## 3. 技术架构

### 3.1 整体架构

```
┌──────────────────────────────────────────────────────┐
│                    浏览器 (Vue 3 SPA)                  │
│  Element Plus UI / Pinia Store / Vue Router / Axios   │
└────────────┬────────────────────────────┬────────────┘
             │ :5173 (Vite Dev Server)    │
             │   proxy /api → :8080       │
             ▼                            ▼
┌──────────────────────────────────────────────────────┐
│              Spring Boot 3.2.7 (Java 17)              │
│  Controller → Service → Mapper → DB                  │
│  JWT Interceptor / CORS Filter / Static Resources    │
└────────────┬─────────────────────────────────────────┘
             │
      ┌──────┴──────┐
      ▼              ▼
   ┌─────┐      ┌────────┐
   │ H2  │ dev  │ MySQL  │ prod
   │(文件)│      │(3306)  │
   └─────┘      └────────┘
```

### 3.2 后端分层架构

典型的 **Controller → Service → Mapper → Entity** 分层：

```
controller/   (8 Controllers)
    │  @RestController, @RequestMapping
    ▼
service/      (8 接口 + 8 实现)
    │  @Service, 业务逻辑
    ▼
mapper/       (7 Mapper 接口)
    │  extends BaseMapper<T>, MyBatis-Plus
    ▼
entity/       (7 实体类)
    │  @TableName, ORM 映射
    ▼
Database      (H2 dev / MySQL prod)
```

**横切关注点：**
- `common/Result<T>` — 统一 `{code: 200, message: "...", data: ...}` 响应格式
- `config/JwtInterceptor` — 从 ThreadLocal 提取当前用户 ID
- `config/WebConfig` — CORS 全局放开 `/api/**`，JWT 放行登录/注册

### 3.3 前端组件树

```
App.vue ─── <router-view> (fade transition)
  │
  ├─ 前台路由 (无需 auth)
  │   ├─ /            → Home.vue
  │   ├─ /recipe/:id  → RecipeDetail.vue
  │   ├─ /search      → Search.vue
  │   ├─ /login       → Login.vue      (meta: guest)
  │   └─ /register    → Register.vue   (meta: guest)
  │
  ├─ 前台路由 (需 auth)
  │   ├─ /publish     → Publish.vue    (meta: requiresAuth)
  │   ├─ /publish/:id → EditRecipe     (meta: requiresAuth)
  │   └─ /profile     → Profile.vue    (meta: requiresAuth)
  │
  ├─ 后台路由 (需 auth + ADMIN 角色)
  │   └─ /admin       → AdminLayout.vue
  │       ├─ /admin            → Dashboard.vue (ECharts)
  │       ├─ /admin/recipes    → RecipeManage.vue
  │       ├─ /admin/ingredients→ IngredientManage.vue
  │       ├─ /admin/categories → CategoryManage.vue
  │       └─ /admin/users      → UserManage.vue
  │
  └─ /* → NotFound.vue (404)
```

### 3.4 数据库 ER 模型

```
  ┌──────────┐       ┌──────────────┐       ┌──────────┐
  │   User   │       │    Recipe    │       │ Category │
  ├──────────┤      ┌┤──────────────┤┐      ├──────────┤
  │ id (PK)  │──┐   ││ id (PK)      ││   ┌──│ id (PK)  │
  │ username │  │   ││ title        ││   │  │ name     │
  │ password │  │   ││ description  ││   │  │ sort_order│
  │ nickname │  │   ││ cover_image  ││   │  └──────────┘
  │ avatar   │  │   ││ cooking_time ││   │
  │ role     │  │   ││ difficulty   ││   │  ┌─────────────────┐
  └──────────┘  │   ││ servings     ││   │  │RecipeIngredient  │
                │   ││ steps (JSON) ││   │  ├─────────────────┤
                │   ││ category_id ─┼┼───┘  │ recipe_id (FK)   │
                │   ││ user_id ─────┼┼─┐    │ ingredient_id──┐ │
                │   ││ status       ││ │    │ amount          │ │
                │   ││ view_count   ││ │    │ unit            │ │
                │   │└──────────────┘│ │    └─────────────────┘ │
                │   └───────┬────────┘ │                        │
                ▼           │          │    ┌──────────────┐    │
  ┌──────────┐              │          │    │  Ingredient  │◄───┘
  │ Favorite │              │          │    ├──────────────┤
  ├──────────┤              │          │    │ id (PK)      │
  │ user_id  │◄─────────────┘          │    │ name         │
  │ recipe_id│                         │    │ image        │
  └──────────┘                         │    │ description  │
                                       │    │ user_id (FK)─┼───┐
  ┌──────────┐                         │    └──────────────┘   │
  │LikeRecord│                         │                       │
  ├──────────┤                         └───────────────────────┘
  │ user_id  │◄────────────────────────┘
  │ recipe_id│
  └──────────┘
```

**7 张表：** `user`, `category`, `recipe`, `ingredient`, `recipe_ingredient`（多对多关联）, `favorite`, `like_record`

### 3.5 API 接口概览

| 模块 | 方法 | 路径 | 认证 | 说明 |
|------|------|------|------|------|
| Auth | POST | `/api/auth/login` | 无 | 登录 |
| Auth | POST | `/api/auth/register` | 无 | 注册 |
| Recipe | GET | `/api/recipes` | 无 | 分页搜索菜谱 |
| Recipe | GET | `/api/recipes/{id}` | 无 | 菜谱详情 |
| Recipe | POST | `/api/recipes` | JWT | 发布菜谱 |
| Recipe | PUT | `/api/recipes/{id}` | JWT | 更新菜谱 |
| Recipe | DELETE | `/api/recipes/{id}` | JWT | 删除菜谱 |
| Category | CRUD | `/api/categories` | 部分公开 | 分类管理 |
| Ingredient | CRUD | `/api/ingredients` | 部分公开 | 食材管理 |
| Favorite | POST/DELETE | `/api/favorites` | JWT | 收藏/取消 |
| Like | POST/DELETE | `/api/likes` | JWT | 点赞/取消 |
| File | POST | `/api/files/upload` | JWT | 图片上传 |
| Stat | GET | `/api/stats/*` | 部分公开 | 统计数据 |

---

## 4. 启动流程

### 4.1 后端启动

```bash
# 方式一：Maven Wrapper
cd backend
./mvnw spring-boot:run       # Linux/Mac
mvnw.cmd spring-boot:run     # Windows

# 默认 profile=dev，使用 H2 文件数据库
# 端口: 8080
# H2 控制台: http://localhost:8080/h2-console
# 首次启动自动执行 schema-h2.sql 建表并插入种子数据
```

**启动链：**
1. `MeishiApplication.main()` → Spring Boot 启动
2. 加载 `application.yml` (active: dev)
3. 加载 `application-dev.yml` (H2 配置)
4. 执行 `schema-h2.sql` (建表 + 种子数据)
5. `MyBatisPlusConfig` 注册分页拦截器
6. `WebConfig` 配置 CORS + JWT 拦截器 + 静态资源映射
7. 服务就绪在 `:8080`

### 4.2 前端启动

```bash
cd frontend
npm install   # 首次需安装依赖
npm run dev   # Vite 开发服务器 → http://localhost:5173
```

**启动链：**
1. `main.js` → `createApp(App)` → 注册 Pinia → Router → Element Plus（中文）→ 全局图标
2. `router/index.js` → 路由守卫检查 token/role
3. `vite.config.js` → 开发代理 `/api` → `localhost:8080`
4. `App.vue` → 挂载 `<router-view>` + 全局 CSS 变量

---

## 5. 认证流程

```
┌─────────┐     POST /api/auth/login      ┌──────────┐
│ 浏览器   │ ──── {username, password} ────▶│  后端    │
│         │                                │          │
│         │◄── {token, user} ──────────────│ BCrypt   │
│         │                                │ 验证密码 │
│         │                                │ JWT 签名 │
└─────────┘                                └──────────┘
     │
     │  localStorage.setItem('token', token)
     │  localStorage.setItem('user', JSON.stringify(user))
     ▼
┌─────────────────────────────────────────────────────┐
│  后续请求: Authorization: Bearer <token>             │
│  JwtInterceptor → 解析 userId → ThreadLocal         │
│  Controller 中通过 JwtInterceptor.getCurrentUserId() │
│  获取当前用户 ID，进行权限判断                         │
└─────────────────────────────────────────────────────┘
```

---

## 6. 主题设计系统 (guilin.css)

前端使用「桂林山水」主题 CSS 变量系统，色彩命名取材于桂林自然景观：

| CSS 变量 | 值 | 用途 |
|----------|-----|------|
| `--gl-primary` | `#2D8B5E` (桂林碧绿) | 主色 |
| `--gl-primary-light` | `#3CB371` | 主色浅 |
| `--gl-primary-dark` | `#1A6B3C` | 主色深 |
| `--gl-accent` | `#D4A853` (梯田金) | 强调色 |
| `--gl-bg-page` | `#F5F0E8` (宣纸白) | 页面背景 |
| `--gl-ink` | `#2C3E4E` (水墨灰) | 正文色 |

Element Plus 组件内所有主色变量被全局覆盖，实现风格统一。

---

## 7. 配置与环境

| 配置项 | 开发 (dev) | 生产 (prod) |
|--------|-----------|-------------|
| 数据库 | H2 文件 (`./data/delicious`) | MySQL (`localhost:3306/delicious`) |
| DDL | 自动执行 `schema-h2.sql` | 手动管理 (`init.sql` 参考) |
| 数据库用户 | (无) | root/root |
| SQL 日志 | 控制台输出 (StdOutImpl) | 同左 |
| 文件上传 | `./uploads/` | `./uploads/` |
| JWT 密钥 | 硬编码 `delicious-jwt-secret-key-2024-...` | 同左 |
| JWT 过期 | 7 天 (604800000ms) | 同左 |

---

## 8. 存在的问题与改进建议

### 🔴 安全问题

| 问题 | 位置 | 严重性 | 建议 |
|------|------|--------|------|
| JWT 密钥硬编码 | `application.yml:29` | 🔴 高 | 改用环境变量 `JWT_SECRET`，生产环境更换强随机密钥 |
| 数据库密码明文 | `application-prod.yml` | 🔴 高 | 使用环境变量或配置中心（Vault/Spring Cloud Config） |
| CORS 全放行 | `WebConfig.java:27` | 🟡 中 | 生产环境限制 `allowedOriginPatterns` 为具体域名 |
| Token 存 localStorage | `stores/user.js:18-19` | 🟡 中 | XSS 可读取，生产环境建议 httpOnly cookie + CSRF 保护 |

### 🟠 工程化问题

| 问题 | 建议 |
|------|------|
| **无 Git 仓库** | 立即执行 `git init`，添加 `.gitignore`，首次提交 |
| **无 README** | 编写项目文档，至少包含启动步骤和架构说明 |
| **无测试** | 后端添加 JUnit + MockMvc 测试；前端添加 Vitest |
| **无 Lint/Format** | 添加 ESLint + Prettier (前端)，Checkstyle (后端) |
| **无 CI/CD** | 配置 GitHub Actions 或 Jenkins 流水线 |
| **无 Docker** | 添加 Dockerfile + docker-compose.yml 简化部署 |
| **无 .env 文件** | 使用 `.env.example` 管理环境变量模板 |
| **后台残留文件** | `backend/package-lock.json` 是空文件，可以删除 |
| **无 TypeScript** | 前端是纯 JS，建议逐步迁移到 TypeScript 提升可维护性 |

### 🟡 架构建议

| 建议 | 说明 |
|------|------|
| **API 版本化** | 建议添加 `/api/v1/` 前缀，便于后续 API 演进 |
| **接口限流** | 登录/注册等敏感接口添加 Rate Limiting |
| **日志系统** | 替换 `StdOutImpl` 为 Logback/SLF4J，生产环境持久化日志 |
| **图片存储** | 当前存本地文件系统，后续可迁移至 OSS（阿里云/七牛） |
| **缓存层** | 首页热门菜谱、分类列表等高频数据添加 Redis 缓存 |
| **搜索增强** | 当前使用数据库 LIKE 查询，后续可引入 Elasticsearch |

### 🔵 代码质量问题

| 问题 | 位置 | 说明 |
|------|------|------|
| `Result` 类无 Lombok | `common/Result.java` | 手写 getter/setter，而项目已依赖 Lombok，建议统一用 `@Data` |
| 后端无 DTO 校验示例可见 | - | `RecipeDTO` 有 `@Valid` 但未见校验注解细节 |
| 前端 `package.json` 无 `engines` | - | 应声明 Node.js 最低版本要求 |

---

## 9. 总结

**delicious** 是一个功能完整、结构清晰的全栈菜谱分享社区项目。后端采用经典的分层架构，前端使用现代 Vue 3 生态。风格统一的「桂林山水」主题是亮点。

**当前阶段评估：** 功能开发基本完成，处于「可运行但工程化不足」的状态。主要短板在安全配置硬编码、缺乏测试和 CI/CD、无版本控制。建议优先补齐安全配置和 Git 初始化，然后逐步完善工程化基础设施。

**统计一览：**

| 指标 | 数值 |
|------|------|
| 总源码文件 | ~112 |
| 后端 Java 类 | 53 |
| 前端组件/页面 | 20 (Vue SFC) |
| 数据表 | 7 |
| REST API 端点 | ~20+ |
| 前端路由 | 13 |
| 开发端口 | 前端 :5173 / 后端 :8080 |
