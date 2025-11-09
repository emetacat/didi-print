<template>
  <div class="user-shell">
    <header class="user-header">
      <div class="brand">
        <router-link to="/" class="brand-logo">滴滴打印</router-link>
        <span class="brand-subtitle">用户快速下单</span>
      </div>
      <div class="header-actions">
        <router-link to="/owner" class="header-link">机主入口</router-link>
      </div>
    </header>
    <main class="user-content">
      <router-view />
    </main>
  </div>
</template>

<script setup>
// layout only
</script>

<style scoped>
.user-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, #f8fafc 0%, #e0f2fe 100%);
}

.user-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 6vw;
}

.brand {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.brand-logo {
  font-size: 1.6rem;
  font-weight: 700;
  text-decoration: none;
  color: #0f172a;
}

.brand-subtitle {
  font-size: 0.95rem;
  color: #475569;
}

.header-actions {
  display: flex;
  gap: 16px;
}

.header-link {
  color: #0c4a6e;
  text-decoration: none;
  font-weight: 600;
}

.user-content {
  flex: 1;
  display: flex;
  justify-content: center;
  padding: 32px 16px 48px;
}

@media (max-width: 768px) {
  .user-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  .user-content {
    padding-top: 16px;
  }
}
</style>
