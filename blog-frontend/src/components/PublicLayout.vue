<template>
  <div class="public-layout">
    <header class="header">
      <div class="header-inner">
        <router-link to="/" class="logo">My Blog</router-link>
        <nav class="nav">
          <router-link to="/">Home</router-link>
          <router-link to="/categories">Categories</router-link>
          <router-link to="/tags">Tags</router-link>
        </nav>
      </div>
    </header>
    <main class="main">
      <router-view />
    </main>
    <footer class="footer">
      <p>&copy; 2026 My Blog. Powered by Spring Boot &amp; Vue 3</p>
    </footer>
  </div>
</template>

<style scoped>
.public-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: #fff;
  border-bottom: 1px solid #e0e0e0;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 20px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  font-size: 22px;
  font-weight: 700;
  color: #409eff;
}

.nav {
  display: flex;
  gap: 24px;
}

.nav a {
  color: #666;
  font-size: 15px;
  transition: color 0.2s;
}

.nav a:hover,
.nav a.router-link-active {
  color: #409eff;
}

.main {
  flex: 1;
  max-width: 1000px;
  width: 100%;
  margin: 24px auto;
  padding: 0 20px;
}

.footer {
  text-align: center;
  padding: 24px;
  color: #999;
  font-size: 13px;
  border-top: 1px solid #e0e0e0;
  background: #fff;
}
</style>
