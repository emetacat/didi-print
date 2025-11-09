<template>
  <section class="view-shell">
    <header class="view-header">
      <div>
        <h1>仪表盘</h1>
        <p class="subtitle">
          快速了解负责的订单、打印设备、宿舍覆盖情况，并获取常用入口。
        </p>
      </div>
      <router-link class="cta" to="/admin/orders">快速查找订单</router-link>
    </header>

    <div class="stats-grid">
      <StatsCard
        label="打印设备"
        :value="metrics.printers"
        subtitle="活跃设备数量"
      />
      <StatsCard label="打印店主" :value="metrics.owners" subtitle="合作店主账户" />
      <StatsCard
        label="宿舍覆盖"
        :value="metrics.dormitories"
        subtitle="已录入宿舍栋"
      />
      <StatsCard
        label="订单概况"
        :value="orderSummary"
        subtitle="当前仅支持按ID查询"
      />
    </div>

    <section class="panel">
      <header class="panel-header">
        <h2>常用快捷入口</h2>
        <p>在电脑端使用体验最佳，可在安卓端以PWA方式访问。</p>
      </header>
      <div class="shortcuts">
        <router-link to="/admin/orders" class="shortcut-card">
          <div class="shortcut-label">订单管理</div>
          <p>按订单编号检索、下载文件、标记已受理。</p>
        </router-link>
        <router-link to="/admin/printers" class="shortcut-card">
          <div class="shortcut-label">设备管理</div>
          <p>维护打印设备参数、单价及店主关联。</p>
        </router-link>
        <router-link to="/admin/owners" class="shortcut-card">
          <div class="shortcut-label">店主管理</div>
          <p>录入联系方式与配送策略，便于客户可视化选择。</p>
        </router-link>
        <router-link to="/admin/dormitories" class="shortcut-card">
          <div class="shortcut-label">宿舍楼栋</div>
          <p>完善宿舍楼栋数据，提升订单配送效率。</p>
        </router-link>
      </div>
    </section>

    <section v-if="errorMessage" class="error-banner">
      <span>{{ errorMessage }}</span>
      <button @click="reload">重试</button>
    </section>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue';
import StatsCard from '@/components/StatsCard.vue';
import { fetchPrinters } from '@/services/printerService';
import { fetchOwners } from '@/services/ownerService';
import { fetchDormitories } from '@/services/dormitoryService';

const metrics = ref({
  printers: 0,
  owners: 0,
  dormitories: 0
});

const loading = ref(false);
const errorMessage = ref('');

const orderSummary = computed(() => '按需查询');

async function loadMetrics() {
  loading.value = true;
  errorMessage.value = '';
  try {
    const [printerRes, ownerRes, dormRes] = await Promise.all([
      fetchPrinters({ page: 1, size: 1 }),
      fetchOwners({ page: 1, size: 1 }),
      fetchDormitories({ page: 1, size: 1 })
    ]);
    metrics.value = {
      printers: printerRes.total,
      owners: ownerRes.total,
      dormitories: dormRes.total
    };
  } catch (err) {
    errorMessage.value = err?.message || '统计数据获取失败';
  } finally {
    loading.value = false;
  }
}

function reload() {
  if (!loading.value) {
    loadMetrics();
  }
}

onMounted(loadMetrics);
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
}

.view-header h1 {
  margin: 0;
  font-size: 2.1rem;
  color: #111827;
  letter-spacing: -0.01em;
}

.subtitle {
  color: #6b7280;
  font-size: 0.95rem;
  margin-top: 6px;
}

.cta {
  align-self: flex-start;
  padding: 10px 18px;
  border-radius: 999px;
  background: linear-gradient(135deg, #2563eb, #3b82f6);
  color: #fff;
  text-decoration: none;
  font-weight: 600;
  box-shadow: 0 15px 30px rgba(37, 99, 235, 0.25);
  transition: transform 0.2s ease;
}

.cta:hover {
  transform: translateY(-2px);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 20px;
}

.panel {
  background: #fff;
  border-radius: 20px;
  padding: 28px;
  border: 1px solid rgba(15, 23, 42, 0.08);
  box-shadow: 0 20px 40px rgba(15, 23, 42, 0.08);
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.panel-header h2 {
  margin: 0;
  font-size: 1.4rem;
  color: #111827;
}

.panel-header p {
  margin-top: 4px;
  color: #6b7280;
  font-size: 0.95rem;
}

.shortcuts {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.shortcut-card {
  background: linear-gradient(180deg, #f9fafb 0%, #f3f4f6 100%);
  border-radius: 18px;
  padding: 20px;
  text-decoration: none;
  color: #1f2937;
  border: 1px solid rgba(37, 99, 235, 0.1);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.shortcut-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 18px 40px rgba(37, 99, 235, 0.16);
}

.shortcut-label {
  font-weight: 600;
  font-size: 1.05rem;
}

.error-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba(239, 68, 68, 0.12);
  border: 1px solid rgba(239, 68, 68, 0.2);
  color: #b91c1c;
  padding: 14px 18px;
  border-radius: 16px;
}

.error-banner button {
  padding: 8px 14px;
  border-radius: 10px;
  border: none;
  background: rgba(239, 68, 68, 0.2);
  color: inherit;
  cursor: pointer;
}

@media (max-width: 1024px) {
  .stats-grid,
  .shortcuts {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .stats-grid,
  .shortcuts {
    grid-template-columns: repeat(1, minmax(0, 1fr));
  }
}
</style>
