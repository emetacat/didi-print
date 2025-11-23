<template>
  <section class="view-shell">
    <header class="view-header">
      <div>
        <h1>店主管理</h1>
        <p class="subtitle">维护店主联系方式与地址，方便审核与订单匹配。</p>
      </div>
      <button class="create" @click="openCreate">新增店主</button>
    </header>

    <section class="toolbar">
      <input
        v-model="keyword"
        type="search"
        placeholder="按名称 / 电话 / 地址搜索..."
        @keyup.enter="loadOwners"
      />
      <button :disabled="loading" @click="loadOwners">
        {{ loading ? '加载中...' : '刷新列表' }}
      </button>
    </section>

    <DataTable
      :rows="rows"
      :columns="columns"
      :loading="loading"
      empty-text="暂无店主数据"
    >
      <template #cell-addressLine="{ value }">
        <span class="text-muted">{{ value || '未填写' }}</span>
      </template>
      <template #cell-serviceRadiusKm="{ value }">
        <span>{{ value ? `${Number(value).toFixed(1)} km` : '—' }}</span>
      </template>
      <template #cell-supportDelivery="{ value }">
        <span :class="['badge', value ? 'yes' : '']">{{ value ? '支持配送' : '仅自取' }}</span>
      </template>
      <template #cell-deliveryFee="{ value }">{{ formatCurrency(value) }}</template>
      <template #cell-deliveryThreshold="{ value }">
        {{ value ? `${formatCurrency(value)} 起免配送费` : '—' }}
      </template>
      <template #cell-actions="{ row }">
        <div class="table-actions">
          <button class="link" @click="openEdit(row)">编辑</button>
          <button class="link danger" @click="confirmDelete(row)">删除</button>
        </div>
      </template>
    </DataTable>

    <PaginationBar :page="page" :size="size" :total="total" @update:page="onPageChange" />

    <BaseModal :open="showForm" :title="formTitle" @close="closeForm">
      <form class="form-grid" @submit.prevent="submitForm">
        <label>
          店铺名称
          <input v-model.trim="form.name" type="text" required />
        </label>
        <label>
          联系电话
          <input v-model.trim="form.phone" type="tel" required maxlength="11" />
        </label>
        <label>
          联系方式
          <select v-model="form.contact">
            <option value="WECHAT">微信</option>
            <option value="QQ">QQ</option>
            <option value="PHONE">手机号</option>
          </select>
        </label>
        <label>
          联系账号
          <input v-model.trim="form.contactValue" type="text" required />
        </label>
        <label class="wide">
          店铺地址
          <textarea
            v-model.trim="form.addressLine"
            rows="3"
            required
            placeholder="请输入详细地址"
          ></textarea>
        </label>
        <label>
          服务范围（公里）
          <input v-model.number="form.serviceRadiusKm" type="number" step="0.1" min="0" />
        </label>
        <label>
          支持配送
          <select v-model="form.supportDelivery">
            <option :value="true">是</option>
            <option :value="false">否</option>
          </select>
        </label>
        <label>
          配送费用（元）
          <input v-model.number="form.deliveryFee" type="number" step="0.01" min="0" />
        </label>
        <label>
          免配送费阈值（元）
          <input v-model.number="form.deliveryThreshold" type="number" step="0.01" min="0" />
        </label>
      </form>
      <template #footer>
        <button class="secondary" @click="closeForm">取消</button>
        <button :disabled="submitting" @click="submitForm">
          {{ submitting ? '提交中...' : '保存' }}
        </button>
      </template>
    </BaseModal>

    <BaseModal :open="showDeletePrompt" title="删除确认" @close="showDeletePrompt = false">
      <p>确定删除 {{ pendingDelete?.name }} 吗？该操作不可撤销。</p>
      <template #footer>
        <button class="secondary" @click="showDeletePrompt = false">取消</button>
        <button class="danger" :disabled="submitting" @click="performDelete">
          {{ submitting ? '处理中...' : '确认删除' }}
        </button>
      </template>
    </BaseModal>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue';
import DataTable from '@/components/DataTable.vue';
import PaginationBar from '@/components/PaginationBar.vue';
import BaseModal from '@/components/ui/BaseModal.vue';
import { createOwner, deleteOwner, fetchOwners, updateOwner } from '@/services/ownerService';

const columns = [
  { key: 'name', label: '店主' },
  { key: 'phone', label: '电话' },
  { key: 'contact', label: '联系方式' },
  { key: 'contactValue', label: '联系账号' },
  { key: 'addressLine', label: '店铺地址', width: '240px' },
  { key: 'serviceRadiusKm', label: '服务范围', width: '120px' },
  { key: 'supportDelivery', label: '配送', width: '120px' },
  { key: 'deliveryFee', label: '配送费', width: '120px' },
  { key: 'deliveryThreshold', label: '免配送费', width: '120px' },
  { key: 'actions', label: '操作', width: '160px' }
];

const rows = ref([]);
const page = ref(1);
const size = ref(10);
const total = ref(0);
const keyword = ref('');
const loading = ref(false);
const submitting = ref(false);
const showForm = ref(false);
const formMode = ref('create');
const showDeletePrompt = ref(false);
const pendingDelete = ref(null);

const form = reactive(createEmptyForm());

const formTitle = computed(() =>
  formMode.value === 'create' ? '新增店主' : `编辑店主 #${form.id}`
);

function createEmptyForm() {
  return {
    id: null,
    name: '',
    phone: '',
    contact: 'WECHAT',
    contactValue: '',
    addressLine: '',
    serviceRadiusKm: 0,
    supportDelivery: false,
    deliveryFee: 0,
    deliveryThreshold: 0
  };
}

function resetForm() {
  Object.assign(form, createEmptyForm());
}

async function loadOwners() {
  loading.value = true;
  try {
    const { records, total: totalCount } = await fetchOwners({
      page: page.value,
      size: size.value,
      keyword: keyword.value
    });
    rows.value = records || [];
    total.value = totalCount || 0;
  } catch (err) {
    console.error('加载店主列表失败', err);
  } finally {
    loading.value = false;
  }
}

function onPageChange(nextPage) {
  page.value = nextPage;
  loadOwners();
}

function openCreate() {
  formMode.value = 'create';
  resetForm();
  showForm.value = true;
}

function openEdit(row) {
  formMode.value = 'edit';
  resetForm();
  Object.assign(form, {
    id: row.id,
    name: row.name,
    phone: row.phone,
    contact: row.contact,
    contactValue: row.contactValue,
    addressLine: row.addressLine,
    serviceRadiusKm: Number(row.serviceRadiusKm ?? 0),
    supportDelivery: Boolean(row.supportDelivery),
    deliveryFee: Number(row.deliveryFee ?? 0),
    deliveryThreshold: Number(row.deliveryThreshold ?? 0)
  });
  showForm.value = true;
}

function closeForm() {
  showForm.value = false;
}

function normalizedCurrency(value) {
  const num = Number(value);
  if (!Number.isFinite(num) || num < 0) {
    return 0;
  }
  return Number(num.toFixed(2));
}

function normalizedRadius(value) {
  const num = Number(value);
  if (!Number.isFinite(num) || num < 0) {
    return 0;
  }
  return Number(num.toFixed(2));
}

function buildPayload() {
  return {
    name: form.name.trim(),
    phone: form.phone.trim(),
    contact: form.contact,
    contactValue: form.contactValue.trim(),
    addressLine: form.addressLine.trim(),
    serviceRadiusKm: normalizedRadius(form.serviceRadiusKm),
    supportDelivery: Boolean(form.supportDelivery),
    deliveryFee: normalizedCurrency(form.deliveryFee),
    deliveryThreshold: normalizedCurrency(form.deliveryThreshold)
  };
}

async function submitForm() {
  if (!form.name.trim()) {
    alert('请填写店铺名称');
    return;
  }
  if (!form.phone.trim()) {
    alert('请填写联系电话');
    return;
  }
  if (!form.addressLine.trim()) {
    alert('请填写店铺地址');
    return;
  }
  submitting.value = true;
  try {
    const payload = buildPayload();
    if (formMode.value === 'create') {
      await createOwner(payload);
    } else if (form.id) {
      await updateOwner(form.id, payload);
    }
    showForm.value = false;
    loadOwners();
  } catch (err) {
    alert(err?.response?.data?.msg || err?.message || '保存失败，请稍后再试');
  } finally {
    submitting.value = false;
  }
}

function confirmDelete(row) {
  pendingDelete.value = row;
  showDeletePrompt.value = true;
}

async function performDelete() {
  if (!pendingDelete.value?.id) return;
  submitting.value = true;
  try {
    await deleteOwner(pendingDelete.value.id);
    showDeletePrompt.value = false;
    loadOwners();
  } catch (err) {
    alert(err?.response?.data?.msg || err?.message || '删除失败');
  } finally {
    submitting.value = false;
  }
}

function formatCurrency(value) {
  if (value === null || value === undefined) {
    return '0.00';
  }
  const num = Number(value);
  if (Number.isNaN(num)) {
    return '0.00';
  }
  return num.toFixed(2);
}

onMounted(loadOwners);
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
  max-width: 720px;
}

.create {
  padding: 10px 18px;
  border-radius: 16px;
  background: linear-gradient(135deg, #2563eb, #3b82f6);
  color: #fff;
  border: none;
  font-weight: 600;
  cursor: pointer;
}

.toolbar {
  display: flex;
  gap: 12px;
}

.toolbar input {
  flex: 1;
  padding: 12px 16px;
  border-radius: 12px;
  border: 1px solid rgba(37, 99, 235, 0.2);
}

.toolbar button {
  padding: 12px 20px;
  border-radius: 12px;
  border: none;
  background: rgba(37, 99, 235, 0.12);
  color: #1d4ed8;
  font-weight: 600;
  cursor: pointer;
}

.text-muted {
  color: #64748b;
}

.badge {
  display: inline-block;
  padding: 4px 8px;
  border-radius: 12px;
  background: rgba(59, 130, 246, 0.12);
  color: #1d4ed8;
  font-size: 0.85rem;
}

.badge.yes {
  background: rgba(16, 185, 129, 0.12);
  color: #047857;
}

.table-actions {
  display: flex;
  gap: 12px;
}

.link {
  background: none;
  border: none;
  padding: 0;
  color: #2563eb;
  cursor: pointer;
}

.link.danger {
  color: #dc2626;
}

.secondary {
  padding: 10px 16px;
  border-radius: 12px;
  border: 1px solid rgba(148, 163, 184, 0.4);
  background: #fff;
  color: #475569;
  cursor: pointer;
}

.danger {
  padding: 10px 16px;
  border-radius: 12px;
  border: none;
  background: rgba(239, 68, 68, 0.15);
  color: #b91c1c;
  cursor: pointer;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.form-grid label {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 0.95rem;
  color: #475569;
}

.form-grid label.wide {
  grid-column: span 2;
}

.form-grid input,
.form-grid select,
.form-grid textarea {
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid rgba(148, 163, 184, 0.5);
}

textarea {
  resize: vertical;
}

@media (max-width: 768px) {
  .toolbar {
    flex-direction: column;
  }
  .form-grid {
    grid-template-columns: repeat(1, minmax(0, 1fr));
  }
  .form-grid label.wide {
    grid-column: span 1;
  }
}
</style>
