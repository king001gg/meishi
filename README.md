<p align="center">
  <h1 align="center">🍜 Delicious</h1>
  <p align="center"><strong>桂林山水主题 · 全栈菜谱分享社区</strong></p>
  <p align="center">
    <img src="https://img.shields.io/badge/Vue-3.4-4FC08D?logo=vue.js" alt="Vue">
    <img src="https://img.shields.io/badge/Spring%20Boot-3.2.7-6DB33F?logo=springboot" alt="Spring Boot">
    <img src="https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk" alt="Java">
    <img src="https://img.shields.io/badge/Vite-5.4-646CFF?logo=vite" alt="Vite">
    <img src="https://img.shields.io/badge/MyBatis--Plus-3.5.7-2B7CD3" alt="MyBatis-Plus">
    <img src="https://img.shields.io/badge/license-MIT-green" alt="License">
  </p>
</p>

---

## 📖 项目简介

**Delicious**（delicious）是一个全栈美食菜谱分享社区网站。用户可以浏览、搜索、发布菜谱，进行点赞和收藏互动；后台管理员可以管理用户、菜谱、分类、食材等数据。

前端以「**桂林山水**」为主题视觉风格，融合桂林碧绿、梯田金、宣纸白等中国风色彩元素。

> 桂林山水甲天下，阳朔堪称甲桂林。群峰倒影山浮水，无水无山不入神。

---

## ✨ 功能特性

### 🏠 前台功能

| 模块 | 功能 |
|------|------|
| 📋 菜谱浏览 | 首页瀑布流展示、分类筛选、热门推荐 |
| 🔍 搜索 | 全文搜索菜谱名称和描述 |
| 📝 发布菜谱 | 富文本编辑、图片上传、食材选择、难度/时间标注 |
| ❤️ 点赞收藏 | 菜谱点赞、个人收藏管理 |
| 👤 用户系统 | 注册、登录、JWT 认证、个人中心 |
| 📱 响应式 | 适配桌面端和移动端 |

### 🔧 后台管理（Admin）

| 模块 | 功能 |
|------|------|
| 📊 数据看板 | 用户/菜谱/分类统计图表（ECharts） |
| 📋 菜谱管理 | 审核、编辑、删除所有菜谱 |
| 👥 用户管理 | 用户列表、角色管理、状态控制 |
| 📂 分类管理 | 菜谱分类的增删改查 |
| 🥬 食材管理 | 食材库的维护管理 |

---

## 🛠 技术栈

### 前端

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4 | 渐进式 JavaScript 框架 |
| Vite | 5.4 | 下一代前端构建工具 |
| Element Plus | 2.8 | Vue 3 UI 组件库 |
| Pinia | 2.2 | 轻量级状态管理 |
| Vue Router | 4.4 | 官方路由管理器 |
| Axios | 1.7 | HTTP 客户端 |
| ECharts | 5.5 | 数据可视化图表 |
| Sass | 1.77 | CSS 预处理器 |

### 后端

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.7 | Java 企业级框架 |
| MyBatis-Plus | 3.5.7 | 增强型 ORM 框架 |
| JWT | jjwt 0.12.6 | JSON Web Token 认证 |
| BCrypt | Spring Security Crypto | 密码加密 |
| H2 | (内嵌) | 开发环境数据库 |
| MySQL | (驱动已集成) | 生产环境数据库 |
| Thumbnailator | 0.4.20 | 图片压缩处理 |
| Hutool | 5.8.29 | Java 工具集 |

---

## 🚀 快速开始

### 环境要求

- **JDK** 17+
- **Node.js** 18+
- **Maven** 3.6+（或使用 Maven Wrapper）
- **npm** 9+

### 1. 克隆项目

```bash
git clone git@github.com:king001gg/delicious.git
cd delicious
```

### 2. 启动后端

```bash
cd backend

# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

后端启动后：
- API 地址：`http://localhost:8080`
- H2 控制台：`http://localhost:8080/h2-console`（JDBC URL: `jdbc:h2:file:./data/delicious`）
- 默认 profile：`dev`（H2 文件数据库，自动建表+种子数据）

### 3. 启动前端

```bash
cd frontend

# 安装依赖（首次运行）
npm install

# 启动开发服务器
npm run dev
```

前端启动后：
- 页面地址：`http://localhost:5173`
- Vite 自动代理 `/api` 和 `/uploads` 到后端 `:8080`

### 4. 访问应用

打开浏览器访问 **http://localhost:5173**

---

## 📁 项目结构

```
delicious/
├── backend/                           # Spring Boot 后端
│   ├── src/main/java/com/delicious/
│   │   ├── MeishiApplication.java     # 启动入口
│   │   ├── common/                    # Result / 异常处理 / 分页
│   │   ├── config/                    # CORS / JWT / MyBatis-Plus 配置
│   │   ├── controller/                # 控制器（8个）
│   │   │   ├── AuthController        # 登录注册
│   │   │   ├── RecipeController      # 菜谱 CRUD
│   │   │   ├── CategoryController    # 分类管理
│   │   │   ├── IngredientController  # 食材管理
│   │   │   ├── FavoriteController    # 收藏
│   │   │   ├── LikeController        # 点赞
│   │   │   ├── FileController        # 文件上传
│   │   │   └── StatController        # 数据统计
│   │   ├── dto/                       # 数据传输对象
│   │   ├── entity/                    # 实体类（7个）
│   │   ├── mapper/                    # MyBatis-Plus Mapper
│   │   └── service/                   # 服务层
│   └── src/main/resources/
│       ├── application.yml            # 主配置
│       ├── application-dev.yml        # 开发环境（H2）
│       ├── application-prod.yml       # 生产环境（MySQL）
│       └── db/                        # 数据库脚本
│
├── frontend/                          # Vue 3 前端
│   ├── src/
│   │   ├── main.js                    # 应用入口
│   │   ├── App.vue                    # 根组件
│   │   ├── api/                       # API 请求（8个模块）
│   │   ├── router/                    # 路由配置 + 路由守卫
│   │   ├── stores/                    # Pinia 状态管理
│   │   ├── components/                # 可复用组件+布局
│   │   ├── views/                     # 页面组件
│   │   │   └── admin/                 # 后台管理页面
│   │   ├── assets/styles/             # 主题样式
│   │   └── utils/                     # 工具函数
│   ├── vite.config.js                 # Vite 配置
│   └── package.json
│
└── README.md
```

---

## 📡 API 接口

| 方法 | 路径 | 认证 | 说明 |
|------|------|------|------|
| POST | `/api/auth/login` | ✗ | 用户登录 |
| POST | `/api/auth/register` | ✗ | 用户注册 |
| GET | `/api/recipes` | ✗ | 分页搜索菜谱 |
| GET | `/api/recipes/{id}` | ✗ | 菜谱详情 |
| POST | `/api/recipes` | ✓ | 发布菜谱 |
| PUT | `/api/recipes/{id}` | ✓ | 更新菜谱 |
| DELETE | `/api/recipes/{id}` | ✓ | 删除菜谱 |
| GET | `/api/categories` | ✗ | 分类列表 |
| POST | `/api/categories` | ✓ | 新增分类 |
| GET | `/api/ingredients` | ✗ | 食材列表 |
| POST | `/api/favorites` | ✓ | 收藏菜谱 |
| DELETE | `/api/favorites/{id}` | ✓ | 取消收藏 |
| POST | `/api/likes` | ✓ | 点赞菜谱 |
| DELETE | `/api/likes/{id}` | ✓ | 取消点赞 |
| POST | `/api/files/upload` | ✓ | 上传图片 |
| GET | `/api/stats/dashboard` | ✓ | Dashboard 统计 |

> ✓ 需要 JWT Token（Header: `Authorization: Bearer <token>`）

---

## 🎨 设计系统

前端采用「桂林山水」主题 CSS 变量系统：

| 变量 | 色值 | 命名来源 |
|------|------|----------|
| `--gl-primary` | `#2D8B5E` | 桂林碧绿 |
| `--gl-primary-light` | `#3CB371` | 碧绿浅色 |
| `--gl-primary-dark` | `#1A6B3C` | 碧绿深色 |
| `--gl-accent` | `#D4A853` | 梯田金 |
| `--gl-bg-page` | `#F5F0E8` | 宣纸白 |
| `--gl-ink` | `#2C3E4E` | 水墨灰 |

Element Plus 组件全局覆盖，风格统一。 

---

## ⚙️ 环境配置

### 开发环境（dev）

- 数据库：H2 文件存储（`backend/data/delicious.mv.db`）
- 自动建表 + 种子数据
- SQL 日志输出到控制台

### 生产环境（prod）

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

需预先配置 MySQL 数据库并执行 `src/main/resources/db/init.sql`。

| 配置项 | 开发 | 生产 |
|--------|------|------|
| 数据库 | H2 文件 | MySQL |
| 端口 | 8080 | 8080 |
| SQL 日志 | 开启 | 开启 |
| JWT 过期 | 7 天 | 7 天 |

---

## 📝 待办事项

- [ ] JWT 密钥迁移至环境变量
- [ ] 添加单元测试和集成测试
- [ ] Docker 容器化部署
- [ ] CI/CD 流水线
- [ ] 前端 TypeScript 迁移
- [ ] API 限流
- [ ] Redis 缓存层
- [ ] Elasticsearch 搜索增强

---

## 📄 License

MIT © 2024

---

<p align="center">
  <sub>桂林山水甲天下 · 美食与爱不可辜负 🍜</sub>
</p>
