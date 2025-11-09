<template>
  <section class="owner-printers">
    <header class="view-header">
      <div>
        <h1>我的打印设备</h1>
        <p class="subtitle">
          仅列出属于店主编号 {{ ownerId }} 的打印机，可调整单价及支持的纸张规格。
        </p>
      </div>
      <button class="refresh" :disabled="loading" @click="loadPrinters">
        {{ loading ? '加载中...' : '刷新' }}
      </button>
    </header>

    <section v-if="errorMessage" class="error">
      {{ errorMessage }}
    </section>

    <section v-if="printers.length === 0 && !loading" class="empty">
      暂无打印机，请联系管理员协助录入。
    </section>

    <section class="printer-grid">
      <article v-for="printer in printers" :key="printer.id" class="printer-card">
        <header>
          <h2>{{ printer.brand }} {{ printer.model }}</h2>
          <span class="badge">#{{ printer.id }}</span>
        </header>
        <ul class="meta">
          <li>
            <strong>纸张：</strong>{{ printer.paperSupport || '—' }}
          </li>
          <li>
            <strong>彩印模式：</strong>{{ printer.colorSupport || '—' }}
          </li>
          <li>
            <strong>双面：</strong>{{ printer.duplexSupport ? '支持' : '不支持' }}
          </li>
          <li>
            <strong>黑白单价：</strong>¥{{ Number(printer.blackPrice || 0).toFixed(2) }}
          </li>
          <li>
            <strong>彩印单价：</strong>¥{{ Number(printer.colorPrice || 0).toFixed(2) }}
          </li>
        </ul>
        <button class="edit" @click="startEdit(printer)">调整参数</button>
      </article>
    </section>

    <BaseModal :open="Boolean(editingPrinter)" title="更新打印机参数" @close="cancelEdit">
      <form class="edit-form" @submit.prevent="saveEdit">
        <label>
          纸张支持
          <input v-model="editForm.paperSupport" type="text" placeholder="例如 A4, A3, 相纸" />
        </label>
        <label>
          彩印说明
          <input v-model="editForm.colorSupport" type="text" placeholder="CMYK / 黑白" />
        </label>
        <label>
          黑白单价（元/页）
          <input v-model.number="editForm.blackPrice" type="number" step="0.01" min="0" required />
        </label>
        <label>
          彩印单价（元/页）
          <input v-model.number="editForm.colorPrice" type="number" step="0.01" min="0" required />
        </label>
      </form>
      <template #footer>
        <button class="secondary" @click="cancelEdit">取消</button>
        <button class="primary" :disabled="saving" @click="saveEdit">
          {{ saving ? '保存中...' : '保存' }}
        </button>
      </template>
    </BaseModal>
  </section>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue';
import BaseModal from '@/components/ui/BaseModal.vue';
import { fetchPrinters, updatePrinter } from '@/services/printerService';
import { useSessionStore } from '@/stores/sessionStore';

const session = useSessionStore();

const ownerId = computed(() => (session.role === 'owner' ? session.profile?.id : null));
const printers = ref([]);
const loading = ref(false);
const saving = ref(false);
const errorMessage = ref('');

const editingPrinter = ref(null);
const editForm = reactive({
  paperSupport: '',
  colorSupport: '',
  blackPrice: 0,
  colorPrice: 0
});

async function loadPrinters() {
  if (!ownerId.value) {
    if (printers.value.length) {
      printers.value = [];
    }
    errorMessage.value = '';
    return;
  }
  loading.value = true;
  errorMessage.value = '';
  try {
    const response = await fetchPrinters({ page: 1, size: 100 });
    const items = response.records ?? [];
    printers.value = items.filter((printer) => printer.ownerId === ownerId.value);
  } catch (err) {
    errorMessage.value = err?.response?.data?.msg || err?.message || '加载打印机失败';
  } finally {
    loading.value = false;
  }
}

function startEdit(printer) {
  editingPrinter.value = { ...printer };
  editForm.paperSupport = printer.paperSupport || '';
  editForm.colorSupport = printer.colorSupport || '';
  editForm.blackPrice = Number(printer.blackPrice || 0);
  editForm.colorPrice = Number(printer.colorPrice || 0);
}

function cancelEdit() {
  editingPrinter.value = null;
}

async function saveEdit() {
  if (!editingPrinter.value) return;
  saving.value = true;
  errorMessage.value = '';
  const payload = {
    ...editingPrinter.value,
    paperSupport: editForm.paperSupport,
    colorSupport: editForm.colorSupport,
    blackPrice: editForm.blackPrice,
    colorPrice: editForm.colorPrice
  };
  try {
    await updatePrinter(editingPrinter.value.id, payload);
    await loadPrinters();
    cancelEdit();
  } catch (err) {
    errorMessage.value = err?.response?.data?.msg || err?.message || '保存失败';
  } finally {
    saving.value = false;
  }
}

watch(
  ownerId,
  (id) => {
    if (id) {
      loadPrinters();
    } else {
      printers.value = [];
    }
  },
  { immediate: true }
);
</script>

<style scoped>
.owner-printers {
  display: flex;
  flex-direction: column;
  gap: 28px;
}

.view-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.view-header h1 {
  margin: 0;
  font-size: 2rem;
  color: #0f172a;
}

.subtitle {
  margin-top: 6px;
  color: #475569;
}

.refresh {
  padding: 10px 16px;
  border-radius: 12px;
  border: none;
  background: rgba(14, 165, 233, 0.15);
  color: #0369a1;
  font-weight: 600;
  cursor: pointer;
}

.error {
  background: rgba(239, 68, 68, 0.12);
  border: 1px solid rgba(239, 68, 68, 0.2);
  border-radius: 16px;
  padding: 16px 20px;
  color: #b91c1c;
}

.empty {
  background: #fff;
  border-radius: 16px;
  border: 1px dashed rgba(148, 163, 184, 0.4);
  padding: 32px;
  text-align: center;
  color: #475569;
}

.printer-grid {
  display: grid;
  gap: 20px;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
}

.printer-card {
  background: #fff;
  border-radius: 20px;
  padding: 24px;
  box-shadow: 0 20px 40px rgba(15, 23, 42, 0.08);
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.printer-card header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.printer-card h2 {
  margin: 0;
  font-size: 1.2rem;
  color: #0f172a;
}

.badge {
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(14, 165, 233, 0.15);
  color: #0284c7;
  font-weight: 600;
}

.meta {
  list-style: none;
  margin: 0;
  padding: 0;
  display: grid;
  gap: 6px;
}

.meta strong {
  color: #475569;
}

.edit {
  align-self: flex-start;
  padding: 10px 16px;
  border-radius: 12px;
  border: none;
  background: linear-gradient(135deg, #2563eb, #4f46e5);
  color: #fff;
  font-weight: 600;
  cursor: pointer;
}

.edit-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.edit-form label {
  display: flex;
  flex-direction: column;
  gap: 8px;
  color: #1f2937;
}

.edit-form input {
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid rgba(148, 163, 184, 0.4);
}

.secondary,
.primary {
  padding: 10px 16px;
  border-radius: 12px;
  border: none;
  font-weight: 600;
  cursor: pointer;
}

.secondary {
  background: rgba(148, 163, 184, 0.2);
  color: #475569;
}

.primary {
  background: linear-gradient(135deg, #2563eb, #3b82f6);
  color: #fff;
}

@media (max-width: 640px) {
  .view-header {
    flex-direction: column;
    align-items: stretch;
  }
  .refresh {
    align-self: flex-start;
  }
}
</style>
