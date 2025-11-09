<template>
  <section class="view-shell">
    <header class="view-header">
      <div>
        <h1>打印设备</h1>
        <p class="subtitle">
          关联店主与打印参数，方便后续在PC端封装为桌面程序时提供完整的选型信息。
        </p>
      </div>
      <button class="create" @click="openCreate">新增打印机</button>
    </header>

    <section class="toolbar">
      <input
        v-model="keyword"
        type="search"
        placeholder="搜索品牌、型号或纸张支持..."
        @keyup.enter="loadPrinters"
      />
      <button :disabled="loading" @click="loadPrinters">
        {{ loading ? '加载中...' : '刷新列表' }}
      </button>
    </section>

    <DataTable
      :rows="rows"
      :columns="columns"
      :loading="loading"
      empty-text="尚未录入任何打印设备"
    >
      <template #cell-colorSupport="{ value }">
        <span class="badge">{{ value || '—' }}</span>
      </template>
      <template #cell-duplexSupport="{ value }">
        <span :class="['badge', value ? 'yes' : '']">{{ value ? '支持' : '不支持' }}</span>
      </template>
      <template #cell-photoPrint="{ value }">
        <span :class="['badge', value ? 'yes' : '']">{{ value ? '支持' : '—' }}</span>
      </template>
      <template #cell-bulkPrint="{ value }">
        <span :class="['badge', value ? 'yes' : '']">{{ value ? '支持' : '—' }}</span>
      </template>
      <template #cell-blackPrice="{ value }">
        {{ formatCurrency(value) }}
      </template>
      <template #cell-colorPrice="{ value }">
        {{ formatCurrency(value) }}
      </template>
      <template #cell-updatedAt="{ value }">
        {{ formatDateTime(value) }}
      </template>
      <template #cell-actions="{ row }">
        <div class="table-actions">
          <button class="link" @click="openEdit(row)">编辑</button>
          <button class="link danger" @click="confirmDelete(row)">删除</button>
        </div>
      </template>
    </DataTable>

    <PaginationBar
      :page="page"
      :size="size"
      :total="total"
      @update:page="onPageChange"
    />

    <BaseModal :open="showForm" :title="formTitle" @close="closeForm">
      <form class="form-grid" @submit.prevent="submitForm">
        <label>
          店主ID
          <input v-model="form.ownerId" type="number" min="1" required />
        </label>
        <label>
          打印品牌
          <input v-model="form.brand" type="text" required />
        </label>
        <label>
          型号
          <input v-model="form.model" type="text" required />
        </label>
        <label>
          彩印支持
          <input v-model="form.colorSupport" type="text" placeholder="例如 CMYK / Black" />
        </label>
        <label>
          支持双面
          <select v-model="form.duplexSupport">
            <option :value="true">支持</option>
            <option :value="false">不支持</option>
          </select>
        </label>
        <label>
          纸张范围
          <input v-model="form.paperSupport" type="text" placeholder="A4, A3, 相纸等" />
        </label>
        <label>
          设备类型
          <input v-model="form.type" type="text" placeholder="激光 / 喷墨" />
        </label>
        <label>
          支持照片打印
          <select v-model="form.photoPrint">
            <option :value="true">支持</option>
            <option :value="false">不支持</option>
          </select>
        </label>
        <label>
          支持批量打印
          <select v-model="form.bulkPrint">
            <option :value="true">支持</option>
            <option :value="false">不支持</option>
          </select>
        </label>
        <label>
          黑白单价（元/页）
          <input v-model="form.blackPrice" type="number" step="0.01" min="0" required />
        </label>
        <label>
          彩印单价（元/页）
          <input v-model="form.colorPrice" type="number" step="0.01" min="0" required />
        </label>
        <label class="full">
          设备照片URL
          <input
            v-model="form.printerPhoto"
            type="text"
            placeholder="可填CDN地址或留空（后台字段）"
          />
        </label>
      </form>
      <template #footer>
        <button class="secondary" @click="closeForm">取消</button>
        <button :disabled="submitting" @click="submitForm">
          {{ submitting ? '提交中...' : '保存' }}
        </button>
      </template>
    </BaseModal>

    <BaseModal
      :open="showDeletePrompt"
      title="删除确认"
      @close="showDeletePrompt = false"
    >
      <p>确定删除打印机 #{{ pendingDelete?.id }} 吗？此操作不可撤销。</p>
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
import {
  createPrinter,
  deletePrinter,
  fetchPrinters,
  updatePrinter
} from '@/services/printerService';
import { formatCurrency, formatDateTime } from '@/utils/formatters';

const columns = [
  { key: 'id', label: 'ID', width: '80px' },
  { key: 'ownerId', label: '店主ID', width: '100px' },
  { key: 'brand', label: '品牌' },
  { key: 'model', label: '型号' },
  { key: 'colorSupport', label: '彩印模式', width: '120px' },
  { key: 'duplexSupport', label: '双面' },
  { key: 'paperSupport', label: '纸张范围' },
  { key: 'photoPrint', label: '照片' },
  { key: 'bulkPrint', label: '批量' },
  { key: 'blackPrice', label: '黑白单价' },
  { key: 'colorPrice', label: '彩印单价' },
  { key: 'updatedAt', label: '更新时间', width: '160px' },
  { key: 'actions', label: '操作', width: '160px' }
];

const rows = ref([]);
const page = ref(1);
const size = ref(10);
const total = ref(0);
const keyword = ref('');
const loading = ref(false);
const showForm = ref(false);
const submitting = ref(false);
const formMode = ref('create');
const form = reactive(createEmptyForm());
const showDeletePrompt = ref(false);
const pendingDelete = ref(null);

const formTitle = computed(() =>
  formMode.value === 'create' ? '新增打印机' : `编辑打印机 #${form.id}`
);

function createEmptyForm() {
  return {
    ownerId: '',
    brand: '',
    model: '',
    colorSupport: '',
    duplexSupport: false,
    paperSupport: '',
    type: '',
    photoPrint: false,
    bulkPrint: false,
    blackPrice: 0,
    colorPrice: 0,
    printerPhoto: ''
  };
}

async function loadPrinters() {
  loading.value = true;
  try {
    const response = await fetchPrinters({
      page: page.value,
      size: size.value,
      keyword: keyword.value.trim()
    });
    rows.value = response.records;
    total.value = response.total;
  } catch (err) {
    console.error(err);
  } finally {
    loading.value = false;
  }
}

function onPageChange(newPage) {
  page.value = newPage;
  loadPrinters();
}

function openCreate() {
  formMode.value = 'create';
  Object.assign(form, createEmptyForm());
  showForm.value = true;
}

function openEdit(row) {
  formMode.value = 'edit';
  Object.assign(form, row);
  showForm.value = true;
}

function closeForm() {
  showForm.value = false;
}

async function submitForm() {
  submitting.value = true;
  try {
    if (formMode.value === 'create') {
      await createPrinter(form);
    } else {
      await updatePrinter(form.id, form);
    }
    showForm.value = false;
    loadPrinters();
  } catch (err) {
    console.error(err);
  } finally {
    submitting.value = false;
  }
}

function confirmDelete(row) {
  pendingDelete.value = row;
  showDeletePrompt.value = true;
}

async function performDelete() {
  if (!pendingDelete.value) return;
  submitting.value = true;
  try {
    await deletePrinter(pendingDelete.value.id);
    showDeletePrompt.value = false;
    loadPrinters();
  } catch (err) {
    console.error(err);
  } finally {
    submitting.value = false;
  }
}

onMounted(loadPrinters);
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

.form-grid input,
.form-grid select {
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid rgba(148, 163, 184, 0.5);
}

.form-grid .full {
  grid-column: span 2;
}

@media (max-width: 768px) {
  .toolbar {
    flex-direction: column;
  }
  .form-grid {
    grid-template-columns: repeat(1, minmax(0, 1fr));
  }
  .form-grid .full {
    grid-column: span 1;
  }
}
</style>
