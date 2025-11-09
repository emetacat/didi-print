<template>
  <section class="not-found">
    <h1>页面不存在</h1>
    <p>可能是链接已过期或地址输入错误。</p>
    <router-link to="/" class="back-link">返回首页</router-link>
  </section>
</template>

<style scoped>
.not-found {
  min-height: 60vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16px;
  color: #4b5563;
}

.back-link {
  color: #2563eb;
  text-decoration: none;
  border-bottom: 1px solid transparent;
  padding-bottom: 3px;
}

.back-link:hover {
  border-color: currentColor;
}
</style>
