<template>
  <section class="success-card">
    <div class="icon">✓</div>
    <h1>提交成功</h1>
    <p v-if="orderId">订单编号：{{ orderId }}</p>
    <p>
      机主将很快接收文件，请保持电话畅通。若需补充说明，可以联系合作机主（编号
      {{ ownerId || currentOwnerId || '—' }}）。
    </p>
    <div class="actions">
      <router-link to="/user" class="action primary">继续提交</router-link>
      <router-link to="/" class="action">返回首页</router-link>
    </div>
  </section>
</template>

<script setup>
import { computed } from 'vue';
import { useRoute } from 'vue-router';
import { useSessionStore } from '@/stores/sessionStore';

const props = defineProps({
  orderId: {
    type: [String, Number],
    default: ''
  }
});

const route = useRoute();
const ownerId = route.query.owner;

const session = useSessionStore();
const currentOwnerId = computed(() => {
  if (session.role === 'owner') {
    return session.profile?.id;
  }
  return null;
});
</script>

<style scoped>
.success-card {
  width: min(520px, 100%);
  margin: 0 auto;
  background: #fff;
  border-radius: 24px;
  padding: 40px 36px;
  text-align: center;
  box-shadow: 0 28px 60px rgba(15, 23, 42, 0.16);
}

.icon {
  width: 68px;
  height: 68px;
  border-radius: 50%;
  margin: 0 auto 20px;
  background: rgba(34, 197, 94, 0.15);
  color: #16a34a;
  font-size: 2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
}

h1 {
  margin: 0;
  font-size: 1.8rem;
  color: #0f172a;
}

p {
  margin: 12px 0;
  color: #475569;
  line-height: 1.6;
}

.actions {
  margin-top: 24px;
  display: flex;
  gap: 16px;
  justify-content: center;
}

.action {
  padding: 12px 20px;
  border-radius: 999px;
  border: none;
  background: rgba(37, 99, 235, 0.12);
  color: #1d4ed8;
  text-decoration: none;
  font-weight: 600;
}

.action.primary {
  background: linear-gradient(135deg, #2563eb, #6366f1);
  color: #fff;
}
</style>
