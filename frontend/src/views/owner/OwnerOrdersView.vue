<template>
  <section class="owner-orders">
    <header class="view-header">
      <div>
        <h1>我的订单</h1>
        <p class="subtitle">
          仅显示与店主编号 {{ ownerId }} 匹配的订单，可按订单号快速查询并标记受理。
        </p>
      </div>
      <div class="owner-meta" v-if="ownerProfile">
        <span>{{ ownerProfile.name }}</span>
        <span class="badge">店主 #{{ ownerProfile.id }}</span>
      </div>
    </header>

    <section class="search-panel">
      <label for="ownerOrderId">订单编号</label>
      <div class="search-row">
        <input
          id="ownerOrderId"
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
        系统暂未提供列表，可先与用户协商后向管理员申请完善功能。
      </p>
    </section>

    <section v-if="errorMessage" class="error">
      {{ errorMessage }}
    </section>

    <section v-if="order" class="order-section">
      <OrderSummaryCard :order="order" />

      <div v-if="order.status === 'pending'" class="accept-panel">
        <h3>标记订单已受理</h3>
        <textarea
          v-model="acceptNote"
          rows="3"
          placeholder="记录受理备注，例如 30 分钟后自取"
        ></textarea>
        <div class="accept-actions">
          <button :disabled="accepting" @click="onAccept">
            {{ accepting ? '提交中...' : '确认受理' }}
          </button>
          <span>受理后系统将记录您的店主编号与备注。</span>
        </div>
      </div>
      <div v-else class="info">
        <strong>状态提示：</strong> 该订单已于 {{ formatDateTime(order.acceptedAt) }}
        被 {{ order.acceptedBy ?? '—' }} 受理。
      </div>
    </section>
  </section>
</template>

<script setup>
import { computed, ref } from 'vue';
import OrderSummaryCard from '@/components/orders/OrderSummaryCard.vue';
import { fetchOrderById, acceptOrder } from '@/services/orderService';
import { formatDateTime } from '@/utils/formatters';
import { useSessionStore } from '@/stores/sessionStore';

const session = useSessionStore();

const ownerProfile = computed(() => (session.role === 'owner' ? session.profile : null));
const ownerId = computed(() => ownerProfile.value?.id);

const orderIdInput = ref('');
const order = ref(null);
const searching = ref(false);
const errorMessage = ref('');
const acceptNote = ref('');
const accepting = ref(false);

async function searchOrder() {
  if (!orderIdInput.value) {
    errorMessage.value = '请输入订单编号';
    return;
  }
  if (!ownerId.value) {
    errorMessage.value = '请先登录机主账号';
    return;
  }
  searching.value = true;
  errorMessage.value = '';
  order.value = null;
  try {
    const result = await fetchOrderById(orderIdInput.value);
    if (result.ownerId !== ownerId.value) {
      errorMessage.value = '该订单不属于当前店主，无法查看';
      return;
    }
    order.value = result;
    acceptNote.value = '';
  } catch (err) {
    errorMessage.value = err?.response?.data?.msg || err?.message || '查询失败';
  } finally {
    searching.value = false;
  }
}

async function onAccept() {
  if (!order.value?.id) return;
  accepting.value = true;
  try {
    const accepted = await acceptOrder(order.value.id, acceptNote.value);
    order.value = accepted;
  } catch (err) {
    errorMessage.value = err?.response?.data?.msg || err?.message || '受理失败';
  } finally {
    accepting.value = false;
  }
}
</script>

<style scoped>
.owner-orders {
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
  color: #0f172a;
}

.subtitle {
  color: #475569;
  margin-top: 6px;
}

.owner-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
  align-items: flex-end;
  color: #0369a1;
  font-weight: 600;
}

.badge {
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(14, 165, 233, 0.15);
  color: #0369a1;
}

.search-panel {
  background: #fff;
  border-radius: 18px;
  border: 1px solid rgba(14, 165, 233, 0.15);
  padding: 24px;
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
  border: 1px solid rgba(14, 165, 233, 0.3);
}

button {
  padding: 12px 20px;
  border-radius: 12px;
  border: none;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  color: #fff;
  font-weight: 600;
  cursor: pointer;
}

.hint {
  margin: 0;
  color: #64748b;
  font-size: 0.9rem;
}

.error {
  background: rgba(239, 68, 68, 0.12);
  border: 1px solid rgba(239, 68, 68, 0.2);
  border-radius: 16px;
  padding: 16px 20px;
  color: #b91c1c;
}

.order-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.accept-panel {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  border: 1px solid rgba(34, 197, 94, 0.18);
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.accept-panel h3 {
  margin: 0;
  color: #047857;
}

textarea {
  resize: vertical;
  border-radius: 12px;
  border: 1px solid rgba(34, 197, 94, 0.24);
  padding: 10px 14px;
  font-size: 1rem;
  font-family: inherit;
}

.accept-actions {
  display: flex;
  gap: 12px;
  align-items: center;
  color: #64748b;
  font-size: 0.9rem;
}

.accept-actions button {
  background: linear-gradient(135deg, #10b981, #059669);
}

.info {
  background: rgba(14, 165, 233, 0.12);
  border-radius: 16px;
  padding: 18px 24px;
  color: #0369a1;
}

.link {
  background: none;
  border: none;
  padding: 0;
  color: #2563eb;
  cursor: pointer;
}

@media (max-width: 768px) {
  .view-header {
    flex-direction: column;
    align-items: stretch;
  }
  .owner-meta {
    align-items: flex-start;
  }
  .search-row {
    flex-direction: column;
  }
  button {
    width: 100%;
  }
}
</style>
