# 博客前端界面 — 实施计划

## 前置条件

- 后端 API 已部署在 `http://localhost:8080`（从之前 MVP 开发而来）
- Node.js 16+ 可用（需确认）

## 实施步骤（共 8 步）

---

### Step 1: 初始化 Vue 3 项目

创建 `blog-frontend/` 目录并初始化：

```bash
npm create vite@latest blog-frontend -- --template vue
cd blog-frontend
npm install
npm install vue-router@4 pinia axios element-plus @element-plus/icons-vue @kangc/v-md-editor
```

配置 `vite.config.js` 添加 proxy：
```js
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080'
    }
  }
})
```

**验证**：`npm run dev` 启动不报错。

---

### Step 2: 基础框架搭建

创建文件：
- `src/main.js` — 注册 Router, Pinia, Element Plus
- `src/router/index.js` — 空路由表
- `src/stores/auth.js` — token 存储 + 登录状态
- `src/stores/app.js` — 全局 loading
- `src/api/request.js` — Axios 实例 + 请求/响应拦截器
- `src/api/auth.js` — login API
- `src/App.vue` — `<router-view />`

**验证**：页面空白不报错，控制台无异常。

---

### Step 3: 前台布局 + 公共组件

创建：
- `src/components/PublicLayout.vue` — 顶栏 + 页脚 + `<router-view />`
- `src/components/ArticleCard.vue` — 文章卡片（标题、摘要、分类、日期）

配置前台路由：
```js
{ path: '/', component: PublicLayout, children: [
  { path: '', name: 'Home', component: () => import('...') },
  { path: 'article/:id', name: 'ArticleDetail', component: () => import('...') },
  { path: 'categories', name: 'Categories', component: () => import('...') },
  { path: 'tags', name: 'Tags', component: () => import('...') },
]}
```

**验证**：访问 `http://localhost:5173/` 看到布局骨架。

---

### Step 4: 前台页面

实现 4 个页面组件：
1. **Home.vue** — 文章列表（分页），Element Plus 的 Pagination，按分类/标签筛选
2. **ArticleDetail.vue** — 文章详情，v-md-editor 渲染 Markdown，显示分类/标签
3. **Categories.vue** — 分类列表（卡片式），点击跳转首页按该分类筛选
4. **Tags.vue** — 标签列表（标签云），点击跳转首页按该标签筛选

**验证**：所有前台页面正常显示，API 调用无误。

---

### Step 5: 后台布局 + 路由守卫

创建：
- `src/components/AdminLayout.vue` — 侧栏（el-menu）+ 顶栏 + `<router-view />`

配置后台路由：
```js
{ path: '/admin/login', name: 'Login', component: () => import('...') }
{ path: '/admin', component: AdminLayout, children: [
  { path: 'articles', name: 'ArticleList', component: () => import('...') },
  { path: 'articles/create', name: 'ArticleCreate', component: () => import('...') },
  { path: 'articles/:id/edit', name: 'ArticleEdit', component: () => import('...') },
  { path: 'categories', name: 'CategoryManage', component: () => import('...') },
  { path: 'tags', name: 'TagManage', component: () => import('...') },
]},
```

**导航守卫**：
```js
router.beforeEach((to) => {
  if (to.path.startsWith('/admin') && to.path !== '/admin/login') {
    if (!localStorage.getItem('token')) return '/admin/login'
  }
})
```

**验证**：访问 `/admin/articles` 自动跳转登录页。

---

### Step 6: 登录页 + 后台文章管理

- **Login.vue** — el-form 登录表单，调 login API，成功后存 token 跳转
- **ArticleList.vue** — el-table 展示文章列表，el-pagination 翻页，筛选 el-select，删除 el-popconfirm
- **ArticleEditor.vue** — 标题 el-input，Markdown 编辑器（v-md-editor），分类/标签 el-select，保存/发布按钮

**验证**：能登录、看到文章列表、新建/编辑/删除文章。

---

### Step 7: 后台分类 + 标签管理

- **CategoryManage.vue** — el-table 列表 + el-dialog 新建/编辑 + 删除确认
- **TagManage.vue** — el-table 列表 + el-dialog 新建 + 删除确认

**验证**：能 CRUD 分类和标签，删除有文章的分类时后端返回错误，前端提示。

---

### Step 8: 联调 + 完善

- 完整的 CRUD 流程测试
- 错误处理：网络错误、401 跳转、表单验证
- 样式微调：前后台区分配色，前台移动端适配

**验证**：全部功能可用，不报错。

---

## 验证方式

```bash
# 启动后端（项目根目录）
cd ..
java -jar target/blog-1.0.0-SNAPSHOT.jar

# 启动前端（新终端）
cd blog-frontend
npm run dev

# 打开浏览器
# 前台: http://localhost:5173/
# 后台: http://localhost:5173/admin/articles
# 登录: admin / admin123
```
