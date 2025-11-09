<template>
  <section class="order-card">
    <header class="order-header">
      <div>
        <h2>订单 #{{ order.id }}</h2>
        <p>提交时间：{{ formatDateTime(order.createdAt) }}</p>
      </div>
      <div class="header-right">
        <span :class="['status-badge', order.status]">{{
          statusText(order.status)
        }}</span>
        <slot name="actions"></slot>
      </div>
    </header>
    <div class="meta-grid">
      <div>
        <span class="meta-label">用户ID</span>
        <span class="meta-value">{{ order.userId ?? '—' }}</span>
      </div>
      <div>
        <span class="meta-label">店主ID</span>
        <span class="meta-value">{{ order.ownerId ?? '—' }}</span>
      </div>
      <div>
        <span class="meta-label">打印机ID</span>
        <span class="meta-value">{{ order.printerId ?? '—' }}</span>
      </div>
      <div>
        <span class="meta-label">纸张类型</span>
        <span class="meta-value">{{ order.paperType ?? '—' }}</span>
      </div>
      <div>
        <span class="meta-label">彩印</span>
        <span class="meta-value">{{ formatBoolean(order.color === 'color') }}</span>
      </div>
      <div>
        <span class="meta-label">双面打印</span>
        <span class="meta-value">{{ formatBoolean(order.duplex) }}</span>
      </div>
      <div>
        <span class="meta-label">份数</span>
        <span class="meta-value">{{ order.copies ?? '—' }}</span>
      </div>
      <div>
        <span class="meta-label">页数</span>
        <span class="meta-value">{{ order.subtotalPages ?? '—' }}</span>
      </div>
      <div>
        <span class="meta-label">取件方式</span>
        <span class="meta-value">{{ deliveryText(order.delivery) }}</span>
      </div>
      <div>
        <span class="meta-label">配送费</span>
        <span class="meta-value">{{ formatCurrency(order.deliveryFee) }}</span>
      </div>
      <div>
        <span class="meta-label">打印费用</span>
        <span class="meta-value">{{ formatCurrency(order.subtotalPrice) }}</span>
      </div>
      <div>
        <span class="meta-label">订单总价</span>
        <span class="meta-value price">{{ formatCurrency(order.totalPrice) }}</span>
      </div>
    </div>
    <section class="section">
      <h3>备注</h3>
      <p>{{ order.note || '（无）' }}</p>
    </section>
    <section class="section">
      <h3>文件信息</h3>
      <div class="file-row">
        <div>
          <div class="file-name">{{ order.fileOriginalName || order.fileStoredName || '未记录文件名' }}</div>
          <div class="file-meta">
            <span>{{ order.fileContentType || '未知类型' }}</span>
            <span>·</span>
            <span>{{ formatBytes(order.fileSize) }}</span>
          </div>
        </div>
        <a :href="downloadUrl" class="download-link">下载文件</a>
      </div>
    </section>
    <section class="section" v-if="order.status === 'accepted'">
      <h3>受理信息</h3>
      <div class="meta-grid accepted">
        <div>
          <span class="meta-label">受理人ID</span>
          <span class="meta-value">{{ order.acceptedBy ?? '—' }}</span>
        </div>
        <div>
          <span class="meta-label">受理时间</span>
          <span class="meta-value">{{ formatDateTime(order.acceptedAt) }}</span>
        </div>
        <div class="full">
          <span class="meta-label">受理备注</span>
          <span class="meta-value">{{ order.acceptNote || '（无）' }}</span>
        </div>
      </div>
    </section>
  </section>
</template>

<script setup>
import { computed } from 'vue';
import { buildOrderFileUrl } from '@/services/orderService';
import {
  formatBoolean,
  formatBytes,
  formatCurrency,
  formatDateTime
} from '@/utils/formatters';

const props = defineProps({
  order: {
    type: Object,
    required: true
  }
});

const downloadUrl = computed(() => buildOrderFileUrl(props.order.id));

function statusText(status) {
  if (!status) return '未知';
  if (status === 'pending') return '待受理';
  if (status === 'accepted') return '已受理';
  return status;
}

function deliveryText(value) {
  if (!value) return '—';
  const map = {
    self_pickup: '自取',
    delivery: '配送',
    express: '快递'
  };
  return map[value] || value;
}
</script>

<style scoped>
.order-card {
  background: #fff;
  border-radius: 20px;
  border: 1px solid rgba(15, 23, 42, 0.08);
  padding: 28px;
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.12);
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.order-header h2 {
  margin: 0;
  font-size: 1.6rem;
  color: #111827;
}

.order-header p {
  margin: 4px 0 0;
  color: #6b7280;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.status-badge {
  padding: 6px 14px;
  border-radius: 999px;
  font-size: 0.85rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.04em;
}

.status-badge.pending {
  background: rgba(252, 211, 77, 0.2);
  color: #b45309;
}

.status-badge.accepted {
  background: rgba(74, 222, 128, 0.2);
  color: #047857;
}

.meta-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.meta-label {
  display: block;
  font-size: 0.8rem;
  letter-spacing: 0.05em;
  color: #9ca3af;
  text-transform: uppercase;
  margin-bottom: 8px;
}

.meta-value {
  font-size: 1.05rem;
  color: #1f2937;
  font-weight: 600;
}

.meta-value.price {
  color: #1d4ed8;
}

.section h3 {
  margin: 0 0 12px;
  color: #111827;
  font-size: 1.1rem;
}

.section p {
  margin: 0;
  color: #4b5563;
  line-height: 1.6;
}

.file-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  padding: 18px;
  border-radius: 16px;
  background: linear-gradient(90deg, #eef2ff, #eff6ff);
}

.file-name {
  font-weight: 600;
  color: #1f2937;
}

.file-meta {
  display: flex;
  gap: 8px;
  color: #6b7280;
  font-size: 0.9rem;
  margin-top: 4px;
}

.download-link {
  text-decoration: none;
  background: #1d4ed8;
  color: #fff;
  padding: 10px 18px;
  border-radius: 14px;
  font-weight: 600;
  box-shadow: 0 16px 32px rgba(29, 78, 216, 0.25);
}

.accepted .full {
  grid-column: span 2;
}

@media (max-width: 1024px) {
  .meta-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .meta-grid {
    grid-template-columns: repeat(1, minmax(0, 1fr));
  }
  .file-row {
    flex-direction: column;
    align-items: flex-start;
  }
  .download-link {
    width: 100%;
    text-align: center;
  }
}
</style>
