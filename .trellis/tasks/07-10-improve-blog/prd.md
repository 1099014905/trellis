# 博客系统前端界面

## 目标

为现有的 Spring Boot 博客后端（RESTful API）开发一套完整的前端界面，包含管理员后台和读者前台展示。

## 技术选型

| 类别 | 选择 |
|------|------|
| 框架 | Vue 3 (Composition API) |
| 构建工具 | Vite |
| UI 组件库 | Element Plus |
| HTTP 请求 | Axios |
| 路由 | Vue Router 4 |
| 状态管理 | Pinia |
| Markdown 编辑 | vue-markdown-editor / mavon-editor |

## 功能范围

### 管理后台（`/admin/*`）

| 页面 | 功能 | API 对接 |
|------|------|----------|
| **登录** | 用户名/密码登录，存储 JWT Token | `POST /api/auth/login` |
| **文章列表** | 分页展示、按分类/标签/关键词筛选、状态筛选 | `GET /api/articles` |
| **文章编辑** | 新建/编辑文章，Markdown 编辑器，选择分类和标签 | `POST/PUT /api/articles` |
| **分类管理** | 分类列表、新建、编辑、删除（有文章时禁止删除） | `GET/POST/PUT/DELETE /api/categories` |
| **标签管理** | 标签列表、新建、删除 | `GET/POST/DELETE /api/tags` |

### 前台展示（`/*`）

| 页面 | 功能 | API 对接 |
|------|------|----------|
| **首页** | 文章列表（分页），按分类/标签筛选，搜索 | `GET /api/articles` |
| **文章详情** | Markdown 渲染展示，作者、分类、标签信息 | `GET /api/articles/{id}` |
| **分类页** | 展示所有分类及其文章数 | `GET /api/categories` |
| **标签页** | 展示所有标签及其文章数 | `GET /api/tags` |

## 路由设计

```
/                    → 前台首页（文章列表）
/article/:id         → 文章详情
/categories          → 分类展示
/tags                → 标签展示

/admin/login         → 管理员登录
/admin/articles      → 文章管理列表
/admin/articles/create  → 新建文章
/admin/articles/:id/edit → 编辑文章
/admin/categories    → 分类管理
/admin/tags          → 标签管理
```

## 项目结构

```
blog-frontend/
├── index.html
├── vite.config.js
├── package.json
├── src/
│   ├── App.vue
│   ├── main.js
│   ├── router/
│   │   └── index.js          # Vue Router 配置
│   ├── stores/
│   │   └── auth.js            # Pinia 认证状态
│   ├── api/
│   │   ├── request.js         # Axios 封装 + 拦截器
│   │   ├── auth.js            # 认证 API
│   │   ├── articles.js        # 文章 API
│   │   ├── categories.js      # 分类 API
│   │   └── tags.js            # 标签 API
│   ├── views/
│   │   ├── admin/
│   │   │   ├── Login.vue
│   │   │   ├── ArticleList.vue
│   │   │   ├── ArticleEditor.vue
│   │   │   ├── CategoryManage.vue
│   │   │   └── TagManage.vue
│   │   └── public/
│   │       ├── Home.vue
│   │       ├── ArticleDetail.vue
│   │       ├── Categories.vue
│   │       └── Tags.vue
│   ├── components/
│   │   ├── AdminLayout.vue     # 后台布局（侧边栏+顶栏）
│   │   ├── PublicLayout.vue    # 前台布局（顶栏+页脚）
│   │   ├── ArticleCard.vue     # 文章卡片组件
│   │   └── Pagination.vue      # 分页组件
│   └── styles/
│       └── global.css
```

## 验收标准

- [ ] 前台首页能正确展示文章列表，支持分页
- [ ] 文章详情页能渲染 Markdown 内容
- [ ] 按分类/标签筛选文章功能正常
- [ ] 管理员能登录并进入后台
- [ ] 后台文章编辑支持 Markdown 编写
- [ ] 分类/标签管理支持 CRUD
- [ ] 未登录访问后台页面自动跳转到登录页
- [ ] 所有 API 调用错误有友好的提示

## 注意事项

- 前端是独立项目，与后端通过 REST API 通信，需配置代理解决跨域
- Vite 开发时代理 `/api` 到 `http://localhost:8080`
- JWT Token 存入 localStorage，每次请求通过 Axios 拦截器自动携带
- 后台路由要添加导航守卫，未登录重定向到登录页
