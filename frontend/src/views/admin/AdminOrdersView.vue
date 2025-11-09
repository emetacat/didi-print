<template>
  <section class="view-shell">
    <header class="view-header">
      <div>
        <h1>订单管理</h1>
        <p class="subtitle">
          当前后端尚未提供分页列表，支持通过订单编号快速查询、下载文件并完成受理。
        </p>
      </div>
      <router-link class="to-detail" :to="{ name: 'admin-order-detail', params: { id: sampleId } }">
        示例详情页
      </router-link>
    </header>

    <section class="search-panel">
      <label for="orderId">订单编号</label>
      <div class="search-row">
        <input
          id="orderId"
          v-model="orderIdInput"
          type="number"
          min="1"
          placeholder="输入订单编号，例如 5001"
          @keyup.enter="searchOrder"
        />
        <button :disabled="searching" @click="searchOrder">
          {{ searching ? '查询中...' : '查询订单' }}
        </button>
      </div>
      <p class="hint">
        查询成功后会自动缓存到浏览器本地，方便再次查看。点击“查看详情页”进入单独页面。
      </p>
    </section>

    <transition name="fade">
      <section v-if="errorMessage" class="error">
        {{ errorMessage }}
      </section>
    </transition>

    <transition name="fade">
      <section v-if="order" class="order-section">
        <OrderSummaryCard :order="order">
          <template #actions>
            <button class="link" @click="openInNewTab">新窗口打开</button>
          </template>
        </OrderSummaryCard>

        <div v-if="order.status === 'pending'" class="accept-panel">
          <h3>标记订单已受理</h3>
          <textarea
            v-model="acceptNote"
            rows="3"
            placeholder="记录受理备注（可选）"
          ></textarea>
          <div class="accept-actions">
            <button :disabled="accepting" @click="onAccept">
              {{ accepting ? '提交中...' : '确认受理' }}
            </button>
            <span>受理后状态将更新为“已受理”，受理人取自后台JWT。</span>
          </div>
        </div>
        <div v-else class="info">
          <strong>状态提示：</strong> 该订单已于 {{ formatDateTime(order.acceptedAt) }}
          被受理。
        </div>
      </section>
    </transition>
  </section>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import OrderSummaryCard from '@/components/orders/OrderSummaryCard.vue';
import { fetchOrderById, acceptOrder } from '@/services/orderService';
import { formatDateTime } from '@/utils/formatters';

const route = useRoute();
const router = useRouter();

const orderIdInput = ref('');
const order = ref(null);
const searching = ref(false);
const errorMessage = ref('');
const acceptNote = ref('');
const accepting = ref(false);

const sampleId = computed(() => order.value?.id ?? 1);

function persistCache(value) {
  try {
    localStorage.setItem('lastOrder', JSON.stringify(value));
  } catch (err) {
    console.warn('缓存订单失败', err);
  }
}

function restoreCache() {
  try {
    const cached = localStorage.getItem('lastOrder');
    if (cached) {
      const parsed = JSON.parse(cached);
      if (parsed?.id) {
        order.value = parsed;
        orderIdInput.value = String(parsed.id);
      }
    }
  } catch (err) {
    console.warn('读取缓存失败', err);
  }
}

async function searchOrder() {
  if (!orderIdInput.value) {
    errorMessage.value = '请输入订单编号';
    return;
  }
  searching.value = true;
  errorMessage.value = '';
  try {
    const result = await fetchOrderById(orderIdInput.value);
    order.value = result;
    acceptNote.value = '';
    persistCache(result);
    updateRouteQuery(result.id);
  } catch (err) {
    errorMessage.value = err?.response?.data?.msg || err?.message || '查询失败';
    order.value = null;
  } finally {
    searching.value = false;
  }
}

function updateRouteQuery(id) {
  router.replace({
    name: route.name,
    query: { ...(id ? { id } : {}) }
  });
}

async function onAccept() {
  if (!order.value?.id) return;
  accepting.value = true;
  try {
    const accepted = await acceptOrder(order.value.id, acceptNote.value);
    order.value = accepted;
    persistCache(accepted);
  } catch (err) {
    errorMessage.value = err?.response?.data?.msg || err?.message || '受理失败';
  } finally {
    accepting.value = false;
  }
}

function openInNewTab() {
  if (!order.value?.id) return;
  const url = router.resolve({
    name: 'admin-order-detail',
    params: { id: order.value.id }
  }).href;
  window.open(url, '_blank');
}

watch(
  () => route.query.id,
  (id) => {
    if (id && id !== orderIdInput.value) {
      orderIdInput.value = String(id);
      searchOrder();
    }
  }
);

onMounted(() => {
  if (route.query.id) {
    orderIdInput.value = String(route.query.id);
    searchOrder();
  } else {
    restoreCache();
  }
});
</script>

<style scoped>
.view-shell {
  display: flex;
  flex-direction: column;
  gap: 28px;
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
  max-width: 720px;
}

.to-detail {
  padding: 10px 18px;
  background: rgba(37, 99, 235, 0.1);
  border-radius: 14px;
  color: #1d4ed8;
  text-decoration: none;
  font-weight: 600;
}

.search-panel {
  background: #fff;
  border-radius: 18px;
  border: 1px solid rgba(37, 99, 235, 0.15);
  padding: 24px;
  box-shadow: 0 22px 50px rgba(37, 99, 235, 0.12);
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.search-row {
  display: flex;
  gap: 12px;
}

input[type='number'] {
  flex: 1;
  padding: 12px 16px;
  border-radius: 12px;
  border: 1px solid rgba(37, 99, 235, 0.2);
  font-size: 1rem;
}

button {
  padding: 12px 20px;
  border-radius: 12px;
  border: none;
  background: linear-gradient(135deg, #2563eb, #3b82f6);
  color: #fff;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 18px 32px rgba(37, 99, 235, 0.25);
}

button:disabled {
  background: rgba(59, 130, 246, 0.3);
  cursor: not-allowed;
  box-shadow: none;
}

.hint {
  margin: 0;
  color: #9ca3af;
  font-size: 0.9rem;
}

.order-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.accept-panel {
  background: #fff;
  border-radius: 18px;
  padding: 24px;
  border: 1px solid rgba(16, 185, 129, 0.2);
  box-shadow: 0 20px 48px rgba(16, 185, 129, 0.15);
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.accept-panel h3 {
  margin: 0;
  color: #065f46;
}

textarea {
  resize: vertical;
  border-radius: 12px;
  border: 1px solid rgba(16, 185, 129, 0.25);
  padding: 12px 16px;
  font-size: 1rem;
  font-family: inherit;
}

.accept-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #6b7280;
  font-size: 0.9rem;
}

.accept-actions button {
  background: linear-gradient(135deg, #059669, #10b981);
  box-shadow: 0 18px 40px rgba(16, 185, 129, 0.3);
}

.info {
  background: rgba(59, 130, 246, 0.08);
  border-radius: 16px;
  padding: 18px 24px;
  color: #1d4ed8;
  font-size: 0.95rem;
}

.error {
  background: rgba(239, 68, 68, 0.12);
  border: 1px solid rgba(239, 68, 68, 0.2);
  border-radius: 15px;
  padding: 16px 20px;
  color: #b91c1c;
}

.link {
  background: none;
  color: #2563eb;
  box-shadow: none;
  padding: 0;
}

.link:hover {
  text-decoration: underline;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 768px) {
  .view-header {
    flex-direction: column;
  }
  .search-row {
    flex-direction: column;
  }
  button {
    width: 100%;
  }
}
</style>
