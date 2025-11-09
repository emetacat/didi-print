<template>
  <div class="app-shell">
    <header class="app-header">
      <div class="brand">
        <span class="brand-logo">滴滴打印</span>
        <span class="brand-tagline">管理员后台</span>
      </div>
      <div class="header-actions">
        <router-link to="/admin/orders" class="header-link">订单管理</router-link>
        <router-link to="/admin/printers" class="header-link">设备管理</router-link>
        <router-link to="/admin/owners" class="header-link">机主管理</router-link>
        <router-link to="/admin/dormitories" class="header-link">楼栋管理</router-link>
        <span class="header-divider" />
        <span class="header-username">{{ usernameLabel }}</span>
        <button class="logout-btn" type="button" @click="logout">退出登录</button>
      </div>
    </header>
    <div class="app-body">
      <aside class="app-sidebar">
        <nav>
          <router-link to="/admin" class="nav-item" exact-active-class="active">总览主页</router-link>
          <router-link to="/admin/orders" class="nav-item" exact-active-class="active">订单管理</router-link>
          <router-link to="/admin/printers" class="nav-item" exact-active-class="active">打印设备</router-link>
          <router-link to="/admin/owners" class="nav-item" exact-active-class="active">机主管理</router-link>
          <router-link to="/admin/dormitories" class="nav-item" exact-active-class="active">楼栋管理</router-link>
        </nav>
      </aside>
      <main class="app-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useSessionStore } from '@/stores/sessionStore';
import { logoutAdmin } from '@/services/adminAuthService';

const router = useRouter();
const session = useSessionStore();
const apiBase = (import.meta.env.VITE_API_BASE_URL || '/api').replace(/\/$/, '');

const usernameLabel = computed(() => {
  if (!session?.profile?.username) {
    return '管理员';
  }
  return session.profile.username;
});

function sendLogoutBeacon() {
  if (!session.isAuthenticated || session.role !== 'admin' || !session.token) {
    return;
  }
  const token = session.token;
  const url = `${apiBase}/v1/admin-auth/logout`;
  try {
    fetch(url, {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${token}`
      },
      keepalive: true
    });
  } catch (err) {
    console.warn('admin logout beacon error', err);
  } finally {
    session.clear();
  }
}

const handleUnload = () => {
  sendLogoutBeacon();
};

onMounted(() => {
  window.addEventListener('pagehide', handleUnload);
  window.addEventListener('beforeunload', handleUnload);
});

onBeforeUnmount(() => {
  window.removeEventListener('pagehide', handleUnload);
  window.removeEventListener('beforeunload', handleUnload);
});

async function logout() {
  try {
    await logoutAdmin();
  } catch (err) {
    console.warn('admin logout failed', err);
  } finally {
    session.clear();
    router.replace({ name: 'admin-login' });
  }
}
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f6f8fa;
  color: #1a1d23;
  font-family: "Segoe UI", "Microsoft YaHei", sans-serif;
}

.app-header {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: linear-gradient(90deg, #1d4ed8, #2563eb, #3b82f6);
  color: #fff;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.brand {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.brand-logo {
  font-size: 1.4rem;
  font-weight: 700;
}

.brand-tagline {
  font-size: 0.85rem;
  opacity: 0.85;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-link {
  color: rgba(255, 255, 255, 0.88);
  text-decoration: none;
  font-size: 0.95rem;
  padding-bottom: 2px;
  border-bottom: 2px solid transparent;
}

.header-link.router-link-active {
  border-color: rgba(255, 255, 255, 0.9);
}

.header-divider {
  width: 1px;
  height: 18px;
  background-color: rgba(255, 255, 255, 0.35);
}

.header-username {
  font-size: 0.95rem;
  color: rgba(255, 255, 255, 0.9);
}

.logout-btn {
  padding: 8px 14px;
  border-radius: 10px;
  border: none;
  background: rgba(30, 64, 175, 0.75);
  color: #fff;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s ease;
}

.logout-btn:hover {
  background: rgba(30, 64, 175, 0.9);
}

.app-body {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.app-sidebar {
  width: 220px;
  background-color: #111827;
  padding: 24px 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.nav-item {
  display: block;
  color: rgba(255, 255, 255, 0.66);
  padding: 10px 14px;
  border-radius: 8px;
  text-decoration: none;
  font-size: 0.95rem;
}

.nav-item:hover,
.nav-item.active {
  color: #fff;
  background-color: rgba(59, 130, 246, 0.22);
}

.app-content {
  flex: 1;
  padding: 24px 32px 48px;
  overflow-y: auto;
}

@media (max-width: 1024px) {
  .app-body {
    flex-direction: column;
  }
  .app-sidebar {
    width: 100%;
    flex-direction: row;
    flex-wrap: wrap;
    gap: 8px;
  }
  .nav-item {
    flex: 1 1 calc(50% - 16px);
  }
}
</style>
