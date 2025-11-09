<template>
  <div class="public-shell">
    <header class="public-header">
      <div class="brand">
        <router-link to="/" class="brand-logo">滴滴打印</router-link>
        <span class="brand-subtitle">校园打印服务</span>
      </div>
      <nav class="header-nav">
        <router-link to="/" class="nav-link" exact-active-class="active">首页</router-link>
        <router-link to="/user" class="nav-link" exact-active-class="active">用户提交</router-link>
        <router-link to="/owner" class="nav-link" exact-active-class="active">机主入口</router-link>
      </nav>
    </header>
    <main class="public-content">
      <router-view />
    </main>
    <footer class="public-footer">
      <p>© {{ currentYear }} 滴滴打印 · 校园打印服务平台</p>
    </footer>
  </div>
</template>

<script setup>
import { computed } from 'vue';

const currentYear = computed(() => new Date().getFullYear());
</script>

<style scoped>
.public-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, #f9fafb 0%, #eef2ff 100%);
  color: #111827;
}

.public-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 8vw 12px;
  position: relative;
}

.brand {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.brand-logo {
  font-size: 1.8rem;
  font-weight: 700;
  text-decoration: none;
  color: #1d4ed8;
}

.brand-subtitle {
  font-size: 0.95rem;
  color: #6b7280;
}

.header-nav {
  display: flex;
  gap: 20px;
}

.nav-link {
  color: #374151;
  text-decoration: none;
  font-size: 0.95rem;
  font-weight: 600;
  position: relative;
}

.nav-link.active::after {
  content: '';
  position: absolute;
  left: 0;
  bottom: -4px;
  width: 100%;
  height: 2px;
  background: linear-gradient(90deg, #2563eb, #4f46e5);
}

.public-content {
  flex: 1;
  padding: 0 8vw 48px;
}

.public-footer {
  padding: 24px 8vw 32px;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #6b7280;
  font-size: 0.9rem;
}

@media (max-width: 768px) {
  .public-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  .header-nav {
    width: 100%;
    justify-content: space-between;
  }
  .public-content,
  .public-header,
  .public-footer {
    padding-left: 24px;
    padding-right: 24px;
  }
}
</style>
