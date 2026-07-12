import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  // Public routes
  {
    path: '/',
    component: () => import('../components/PublicLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('../views/public/Home.vue') },
      { path: 'article/:id', name: 'ArticleDetail', component: () => import('../views/public/ArticleDetail.vue') },
      { path: 'categories', name: 'Categories', component: () => import('../views/public/Categories.vue') },
      { path: 'tags', name: 'Tags', component: () => import('../views/public/Tags.vue') }
    ]
  },
  // Admin login (no layout)
  {
    path: '/admin/login',
    name: 'Login',
    component: () => import('../views/admin/Login.vue')
  },
  // Admin routes (with admin layout)
  {
    path: '/admin',
    component: () => import('../components/AdminLayout.vue'),
    redirect: '/admin/articles',
    children: [
      { path: 'articles', name: 'ArticleList', component: () => import('../views/admin/ArticleList.vue') },
      { path: 'articles/create', name: 'ArticleCreate', component: () => import('../views/admin/ArticleEditor.vue') },
      { path: 'articles/:id/edit', name: 'ArticleEdit', component: () => import('../views/admin/ArticleEditor.vue') },
      { path: 'categories', name: 'CategoryManage', component: () => import('../views/admin/CategoryManage.vue') },
      { path: 'tags', name: 'TagManage', component: () => import('../views/admin/TagManage.vue') },
      { path: 'comments', name: 'CommentManage', component: () => import('../views/admin/CommentManage.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// Navigation guard - protect admin routes
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path.startsWith('/admin') && to.path !== '/admin/login') {
    if (!token) {
      next('/admin/login')
      return
    }
  }
  next()
})

export default router
