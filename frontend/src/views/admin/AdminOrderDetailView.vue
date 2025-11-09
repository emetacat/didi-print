<template>
  <section class="view-shell">
    <header class="view-header">
      <div>
        <h1>订单详情</h1>
        <p class="subtitle">通过地址参数加载订单信息，可直接复制链接给同事查看。</p>
      </div>
      <router-link class="back" to="/admin/orders">返回订单管理</router-link>
    </header>

    <section v-if="loading" class="loading">订单信息加载中...</section>

    <section v-else-if="errorMessage" class="error">
      {{ errorMessage }}
    </section>

    <OrderSummaryCard v-else-if="order" :order="order" />

    <section v-else class="empty">
      <p>未找到相关订单，请确认URL中的编号是否正确。</p>
    </section>
  </section>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import OrderSummaryCard from '@/components/orders/OrderSummaryCard.vue';
import { fetchOrderById } from '@/services/orderService';

const props = defineProps({
  id: {
    type: [String, Number],
    required: true
  }
});

const route = useRoute();
const order = ref(null);
const loading = ref(false);
const errorMessage = ref('');

async function loadOrder(orderId) {
  if (!orderId) return;
  loading.value = true;
  errorMessage.value = '';
  order.value = null;
  try {
    order.value = await fetchOrderById(orderId);
  } catch (err) {
    errorMessage.value = err?.response?.data?.msg || err?.message || '加载失败';
  } finally {
    loading.value = false;
  }
}

watch(
  () => props.id,
  (id) => {
    if (id) loadOrder(id);
  }
);

onMounted(() => {
  loadOrder(props.id || route.params.id);
});
</script>

<style scoped>
.view-shell {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.view-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
}

.view-header h1 {
  margin: 0;
  font-size: 2rem;
  color: #111827;
}

.subtitle {
  color: #6b7280;
  font-size: 0.95rem;
  margin-top: 4px;
}

.back {
  padding: 10px 18px;
  border-radius: 14px;
  background: rgba(59, 130, 246, 0.12);
  color: #1d4ed8;
  text-decoration: none;
  font-weight: 600;
}

.loading,
.empty,
.error {
  background: #fff;
  padding: 24px;
  border-radius: 18px;
  border: 1px solid rgba(15, 23, 42, 0.08);
  color: #4b5563;
}

.error {
  color: #b91c1c;
  border-color: rgba(239, 68, 68, 0.3);
  background: rgba(239, 68, 68, 0.12);
}
</style>
