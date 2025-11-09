<template>
  <div class="owner-shell">
    <header class="owner-header">
      <div class="brand">
        <router-link to="/" class="brand-logo">滴滴打印</router-link>
        <span class="brand-subtitle">机主工作台</span>
      </div>
      <div class="header-actions">
        <router-link to="/user" class="header-link">用户下单</router-link>
        <router-link v-if="!isOwner" to="/owner/register" class="header-link">注册</router-link>
        <button v-if="isOwner" class="logout" @click="logout">退出登录</button>
        <router-link v-else to="/owner/login" class="header-link">登录</router-link>
      </div>
    </header>
    <div v-if="!isAuthPage" class="owner-nav">
      <router-link to="/owner/orders" class="nav-item" exact-active-class="active">
        我的订单
      </router-link>
      <router-link to="/owner/printers" class="nav-item" exact-active-class="active">
        我的设备
      </router-link>
      <router-link to="/owner/profile" class="nav-item" exact-active-class="active">
        个人资料
      </router-link>
    </div>
    <main class="owner-content" :class="{ compact: isAuthPage }">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useSessionStore } from '@/stores/sessionStore';
import { logoutOwner } from '@/services/ownerAuthService';

const router = useRouter();
const route = useRoute();
const session = useSessionStore();

const isOwner = computed(() => session.isAuthenticated && session.role === 'owner');
const isAuthPage = computed(() => Boolean(route.meta?.guestOnly));

async function logout() {
  try {
    if (session.role === 'owner' && session.token) {
      await logoutOwner();
    }
  } catch (err) {
    console.warn('owner logout failed', err);
  } finally {
    session.clear();
    router.push({ name: 'owner-login' });
  }
}
</script>

<style scoped>
.owner-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f9fafb;
}

.owner-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 6vw;
  background: linear-gradient(90deg, #0ea5e9, #2563eb);
  color: #fff;
}

.brand {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.brand-logo {
  font-size: 1.5rem;
  font-weight: 700;
  text-decoration: none;
  color: inherit;
}

.brand-subtitle {
  font-size: 0.9rem;
  opacity: 0.8;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-link {
  color: #e0f2fe;
  text-decoration: none;
  font-weight: 600;
}

.logout {
  padding: 8px 14px;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.4);
  background: rgba(255, 255, 255, 0.15);
  color: #fff;
  cursor: pointer;
}

.owner-nav {
  display: flex;
  gap: 12px;
  padding: 16px 6vw 0;
  flex-wrap: wrap;
}

.nav-item {
  padding: 10px 20px;
  border-radius: 999px;
  background: rgba(14, 165, 233, 0.12);
  color: #0f172a;
  text-decoration: none;
  font-weight: 600;
}

.nav-item.active {
  background: rgba(37, 99, 235, 0.2);
  color: #1d4ed8;
}

.owner-content {
  flex: 1;
  padding: 32px 6vw 48px;
}

.owner-content.compact {
  padding-top: 48px;
}

@media (max-width: 768px) {
  .owner-header {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }
  .owner-content {
    padding-left: 24px;
    padding-right: 24px;
  }
}
</style>
