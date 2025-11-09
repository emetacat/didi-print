<template>
  <section class="view-shell">
    <header class="view-header">
      <div>
        <h1>店主管理</h1>
        <p class="subtitle">
          审核机主资料，确保校区 / 分区 / 楼栋信息准确，方便桌面端与移动端快速匹配订单。
        </p>
      </div>
      <button class="create" @click="openCreate">新增店主</button>
    </header>

    <section class="toolbar">
      <input
        v-model="keyword"
        type="search"
        placeholder="按姓名、电话或宿舍筛选..."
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
      empty-text="尚未录入店主信息"
    >
      <template #cell-dormitory="{ row }">
        <span class="text-muted">{{ formatDormitory(row.dormitorySelection) }}</span>
      </template>
      <template #cell-supportDelivery="{ value }">
        <span :class="['badge', value ? 'yes' : '']">{{ value ? '支持配送' : '仅自取' }}</span>
      </template>
      <template #cell-deliveryFee="{ value }">{{ formatCurrency(value) }}</template>
      <template #cell-deliveryThreshold="{ value }">
        {{ value ? `${formatCurrency(value)} 起送` : '无' }}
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
          店主姓名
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
            <option value="PHONE">手机</option>
          </select>
        </label>
        <label>
          联系账号
          <input v-model.trim="form.contactValue" type="text" required />
        </label>

        <fieldset class="dormitory-fieldset">
          <legend>宿舍位置</legend>
          <label>
            校区
            <select v-model="form.dormitory.area" required>
              <option value="" disabled>请选择校区</option>
              <option v-for="option in campusOptions" :key="option.value" :value="option.value">
                {{ option.label }}
              </option>
            </select>
          </label>
          <label>
            分区
            <select v-model="form.dormitory.section" required>
              <option value="" disabled>请选择分区</option>
              <option
                v-for="option in sectionOptions"
                :key="option.value"
                :value="option.value"
              >
                {{ option.label }}
              </option>
            </select>
          </label>
          <label>
            楼栋
            <select v-model="form.dormitory.building" :disabled="buildingOptions.length === 0">
              <option value="">
                {{ buildingOptions.length === 0 ? '无（独栋）' : '请选择楼栋' }}
              </option>
              <option v-for="option in buildingOptions" :key="option" :value="option">
                {{ option }}
              </option>
            </select>
          </label>
          <label>
            宿舍号
            <input
              v-model="form.dormitory.roomNumber"
              type="text"
              inputmode="numeric"
              maxlength="3"
              required
              placeholder="例如 944"
              @input="onRoomNumberInput"
            />
            <small class="hint-text">请输入 3 位数字，首位不能为 0</small>
          </label>
        </fieldset>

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
          配送门槛（元）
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

    <BaseModal
      :open="showDeletePrompt"
      title="删除确认"
      @close="showDeletePrompt = false"
    >
      <p>确定删除 {{ pendingDelete?.name }} 吗？删除后不可恢复。</p>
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
import { computed, onMounted, reactive, ref, watch } from 'vue';
import DataTable from '@/components/DataTable.vue';
import PaginationBar from '@/components/PaginationBar.vue';
import BaseModal from '@/components/ui/BaseModal.vue';
import {
  createOwner,
  deleteOwner,
  fetchOwners,
  updateOwner
} from '@/services/ownerService';

const columns = [
  { key: 'name', label: '姓名' },
  { key: 'phone', label: '电话' },
  { key: 'contact', label: '联系渠道' },
  { key: 'contactValue', label: '联系账号' },
  { key: 'dormitory', label: '宿舍位置', width: '220px' },
  { key: 'supportDelivery', label: '配送', width: '120px' },
  { key: 'deliveryFee', label: '配送费', width: '120px' },
  { key: 'deliveryThreshold', label: '起送额', width: '120px' },
  { key: 'actions', label: '操作', width: '160px' }
];

const campusOptions = [{ label: '南通校区', value: '南通校区' }];

const sectionOptionMap = {
  南通校区: [
    { label: '男生公寓', value: '男生公寓' },
    { label: '女生公寓', value: '女生公寓' },
    { label: '专家楼-男(东)', value: '专家楼-男(东)' },
    { label: '专家楼-女(西)', value: '专家楼-女(西)' },
    { label: '健康1号公寓-男(东)', value: '健康1号公寓-男(东)' },
    { label: '健康1号公寓-女(西)', value: '健康1号公寓-女(西)' }
  ]
};

function createSequentialBuildings(total) {
  return Array.from({ length: total }, (_, idx) => `${idx + 1}号楼`);
}

const buildingOptionMap = {
  男生公寓: createSequentialBuildings(10),
  女生公寓: createSequentialBuildings(8),
  '专家楼-男(东)': [],
  '专家楼-女(西)': [],
  '健康1号公寓-男(东)': [],
  '健康1号公寓-女(西)': []
};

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

const sectionOptions = computed(() => sectionOptionMap[form.dormitory.area] ?? []);
const buildingOptions = computed(() => {
  const base = buildingOptionMap[form.dormitory.section] ?? [];
  const list = [...base];
  if (form.dormitory.building && !list.includes(form.dormitory.building)) {
    list.push(form.dormitory.building);
  }
  return list;
});

watch(
  () => form.dormitory.area,
  (area) => {
    const sections = sectionOptionMap[area] ?? [];
    if (!sections.length) {
      form.dormitory.section = '';
      form.dormitory.building = '';
      return;
    }
    if (!sections.some((item) => item.value === form.dormitory.section)) {
      form.dormitory.section = sections[0].value;
    }
  }
  ,
  { immediate: true }
);

watch(
  () => form.dormitory.section,
  (section) => {
    const buildings = buildingOptionMap[section] ?? [];
    if (!buildings.length) {
      form.dormitory.building = '';
      return;
    }
    if (!form.dormitory.building || !buildings.includes(form.dormitory.building)) {
      form.dormitory.building = buildings[0];
    }
  }
  ,
  { immediate: true }
);

function createEmptyForm() {
  const defaultArea = campusOptions[0]?.value ?? '';
  const defaultSection = sectionOptionMap[defaultArea]?.[0]?.value ?? '';
  const defaultBuilding = buildingOptionMap[defaultSection]?.[0] ?? '';
  return {
    id: null,
    name: '',
    phone: '',
    contact: 'WECHAT',
    contactValue: '',
    dormitory: {
      area: defaultArea,
      section: defaultSection,
      building: defaultBuilding,
      roomNumber: ''
    },
    supportDelivery: false,
    deliveryFee: 0,
    deliveryThreshold: 0
  };
}

function resetForm() {
  Object.assign(form, createEmptyForm());
}

function mapOwnerRecord(record) {
  return {
    ...record,
    dormitorySelection: record.dormitorySelection || {
      area: record.area,
      section: record.section,
      building: record.building,
      roomNumber: record.dormitoryRoom
    }
  };
}

async function loadOwners() {
  loading.value = true;
  try {
    const { records, total: totalCount } = await fetchOwners({
      page: page.value,
      size: size.value,
      keyword: keyword.value
    });
    rows.value = (records || []).map(mapOwnerRecord);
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
    supportDelivery: Boolean(row.supportDelivery),
    deliveryFee: Number(row.deliveryFee ?? 0),
    deliveryThreshold: Number(row.deliveryThreshold ?? 0)
  });
  const dormitory = row.dormitorySelection || {};
  form.dormitory.area = dormitory.area || form.dormitory.area;
  form.dormitory.section = dormitory.section || form.dormitory.section;
  form.dormitory.building = dormitory.building || '';
  form.dormitory.roomNumber = dormitory.roomNumber || '';
  showForm.value = true;
}

function onRoomNumberInput(event) {
  form.dormitory.roomNumber = event.target.value.replace(/\D/g, '').slice(0, 3);
}

function validateRoomNumber() {
  return /^[1-9][0-9]{2}$/.test(form.dormitory.roomNumber);
}

function buildPayload() {
  return {
    name: form.name.trim(),
    phone: form.phone.trim(),
    contact: form.contact,
    contactValue: form.contactValue.trim(),
    dormitorySelection: {
      area: form.dormitory.area,
      section: form.dormitory.section,
      building: form.dormitory.building || null,
      roomNumber: form.dormitory.roomNumber
    },
    supportDelivery: Boolean(form.supportDelivery),
    deliveryFee: Number(form.deliveryFee ?? 0),
    deliveryThreshold: Number(form.deliveryThreshold ?? 0)
  };
}

async function submitForm() {
  if (!validateRoomNumber()) {
    alert('请正确填写 3 位宿舍号（不能以 0 开头）');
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

function closeForm() {
  showForm.value = false;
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
  return Number(value).toFixed(2);
}

function formatDormitory(selection) {
  if (!selection) return '未设置';
  const parts = [
    selection.area?.trim(),
    selection.section?.trim(),
    selection.building?.trim(),
    selection.roomNumber?.trim()
  ].filter(Boolean);
  return parts.length ? parts.join('-') : '未设置';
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

.form-grid input,
.form-grid select {
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid rgba(148, 163, 184, 0.5);
}

.dormitory-fieldset {
  grid-column: span 2;
  border: 1px solid rgba(148, 163, 184, 0.4);
  border-radius: 14px;
  padding: 12px;
  display: grid;
  gap: 12px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.dormitory-fieldset legend {
  font-weight: 600;
  padding: 0 6px;
}

.hint-text {
  color: #64748b;
  font-size: 0.82rem;
}

@media (max-width: 768px) {
  .toolbar {
    flex-direction: column;
  }
  .form-grid,
  .dormitory-fieldset {
    grid-template-columns: repeat(1, minmax(0, 1fr));
  }
}
</style>
