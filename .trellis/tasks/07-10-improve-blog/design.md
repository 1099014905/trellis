# 博客前端界面 — 技术设计

## 架构总览

```
┌─────────────────────┐       REST API        ┌──────────────────┐
│   Vue 3 前端         │  ◄──────────────►     │   Spring Boot    │
│   (blog-frontend/)   │   JWT Auth Header      │   后端 (8080)    │
└─────────────────────┘                        └──────────────────┘
         │
         ├── 管理后台 (/admin/*)  — 需登录
         └── 前台展示 (/*)       — 公开访问
```

- 前端是独立项目，放在 `blog-frontend/` 目录
- Vite 开发服务器（端口 5173）通过 proxy 代理 `/api` 到后端（端口 8080）
- 部署时前端构建为静态文件，可 nginx 托管或由 Spring Boot 打包

## 项目目录结构

```
blog-frontend/
├── index.html
├── vite.config.js          # 开发代理 /api → localhost:8080
├── package.json
├── src/
│   ├── main.js             # 入口：挂载 App, Router, Pinia
│   ├── App.vue             # 根组件，<router-view />
│   ├── router/
│   │   └── index.js        # 路由表 + 导航守卫
│   ├── stores/
│   │   ├── auth.js         # 认证状态 (token, user info)
│   │   └── app.js          # 全局状态 (loading, etc.)
│   ├── api/
│   │   ├── request.js      # Axios 实例 + 拦截器
│   │   ├── auth.js         # login()
│   │   ├── articles.js     # getList, getById, create, update, delete
│   │   ├── categories.js   # getList, create, update, delete
│   │   └── tags.js         # getList, create, delete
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
│   │   ├── AdminLayout.vue     # 侧栏 + 顶栏 + <router-view>
│   │   ├── PublicLayout.vue    # 顶栏 + <router-view> + 页脚
│   │   └── ArticleCard.vue     # 统一的文章卡片
│   └── styles/
│       └── global.css
```

## 路由设计

```
路由表：
  /                  → PublicLayout → Home.vue
  /article/:id       → PublicLayout → ArticleDetail.vue
  /categories        → PublicLayout → Categories.vue
  /tags              → PublicLayout → Tags.vue

  /admin/login       → (无布局)     → Login.vue
  /admin/articles          → AdminLayout → ArticleList.vue
  /admin/articles/create   → AdminLayout → ArticleEditor.vue (新建)
  /admin/articles/:id/edit → AdminLayout → ArticleEditor.vue (编辑)
  /admin/categories        → AdminLayout → CategoryManage.vue
  /admin/tags              → AdminLayout → TagManage.vue
```

**导航守卫**：访问 `/admin/*`（除 login 外）时检查 localStorage 是否有 token，没有则跳转 `/admin/login`。

## 数据流

### 认证流程

```
Login.vue
  └→ POST /api/auth/login → 成功 → 存 token 到 localStorage + Pinia
                                  → 跳转 /admin/articles
  └→ 失败 → 显示错误信息

请求拦截器 (request.js):
  每次请求自动添加 Authorization: Bearer <token>

响应拦截器:
  401 响应 → 清除 token → 跳转登录页
```

### 文章数据流

```
ArticleList.vue
  └→ onMounted → GET /api/articles?page=&size=&categoryId=&keyword=
  └→ 筛选/翻页 → 更新 query → 重新请求
  └→ 删除 → 确认弹窗 → DELETE /api/articles/:id → 刷新列表

ArticleEditor.vue (新建)
  └→ 加载分类/标签列表 → GET /api/categories, GET /api/tags
  └→ 提交 → POST /api/articles → 成功跳转列表页

ArticleEditor.vue (编辑)
  └→ onMounted → GET /api/articles/:id → 填充表单
  └→ 加载分类/标签列表 → GET /api/categories, GET /api/tags  
  └→ 提交 → PUT /api/articles/:id → 成功跳转列表页
```

## UI 布局

### 前台 (PublicLayout)

```
┌─────────────────────────────────────────┐
│  Logo     首页  分类  标签               │  ← 顶栏导航
├─────────────────────────────────────────┤
│  <router-view />                        │  ← 页面内容
│                                         │
├─────────────────────────────────────────┤
│  © 2026 Blog - Powered by Spring Boot   │  ← 页脚
└─────────────────────────────────────────┘
```

### 后台 (AdminLayout)

```
┌────────────┬────────────────────────────┐
│            │  管理员  退出               │  ← 顶栏
│  文章管理   ├────────────────────────────┤
│  分类管理   │                            │
│  标签管理   │  <router-view />           │  ← 内容区
│            │                            │
│  侧栏导航   │                            │
└────────────┴────────────────────────────┘
```

## 关键设计决策

1. **独立前端项目**：不混入 Spring Boot 的 `src/main/resources/static`，保持前后端分离
2. **Vite proxy**：开发时用 `/api` → `http://localhost:8080` 代理，避免跨域问题
3. **JWT 存储**：存 localStorage（简单可靠），退出登录时清除
4. **Markdown 编辑器**：使用 `@kangc/v-md-editor` 或 `mavon-editor`，支持预览
5. **Element Plus**：后台表单直接用 el-form + el-input + el-table，前台卡片自己写样式
6. **无 Pinia 持久化**：页面刷新后重新登录（简单 MVP，后续可加 persisted state）
7. **响应式**：前台页面适配手机端，后台主要面向桌面

## 依赖清单

```json
{
  "dependencies": {
    "vue": "^3.4",
    "vue-router": "^4.3",
    "pinia": "^2.1",
    "axios": "^1.7",
    "element-plus": "^2.7",
    "@element-plus/icons-vue": "^2.3",
    "@kangc/v-md-editor": "^3.0"
  },
  "devDependencies": {
    "vite": "^5.4",
    "@vitejs/plugin-vue": "^5.1"
  }
}
```
