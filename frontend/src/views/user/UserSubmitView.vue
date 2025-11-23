<template>
  <section class="submit-shell">
    <div class="form-card">
      <header class="form-header">
        <h1>Submit print request</h1>
        <p>Upload one or more files, set paper, color, copies, n-up and page range per file. The platform will auto-match an onboarding owner to print.</p>
      </header>

      <form class="form-grid" @submit.prevent="onSubmit">
        <section class="form-section">
          <h2>Upload files</h2>
          <label class="file-input">
            <input
              type="file"
              multiple
              accept=".pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.jpg,.jpeg,.png"
              @change="onFilesChange"
            />
            <span>Select files, supports Word/Excel/PDF/PNG/JPG, each up to 30 MB</span>
          </label>
          <p v-if="!printItems.length" class="hint">Please upload at least one file</p>
          <div v-else class="file-list">
            <article v-for="item in printItems" :key="item.id" class="file-card">
              <header class="file-head">
                <div class="file-meta">
                  <strong>{{ item.name }}</strong>
                  <small>{{ item.type || 'Unknown type' }} · {{ formatSize(item.size) }}</small>
                </div>
                <button type="button" class="link-btn" @click="removeFile(item.id)">Remove</button>
              </header>

              <div class="file-settings">
                <div class="field-row">
                  <label>
                    Paper size
                    <select v-model="item.config.paperSize">
                      <option v-for="opt in paperSizeOptions(item)" :key="opt" :value="opt">
                        {{ opt }}
                      </option>
                    </select>
                  </label>
                  <label>
                    Paper type
                    <select v-model="item.config.paperCategory">
                      <option value="plain">Plain paper</option>
                      <option value="photo">Photo paper</option>
                    </select>
                  </label>
                  <label>
                    Color
                    <div class="segmented">
                      <button
                        type="button"
                        :class="{ active: item.config.color === 'mono' }"
                        @click="item.config.color = 'mono'"
                      >
                        Monochrome
                      </button>
                      <button
                        type="button"
                        :class="{ active: item.config.color === 'color' }"
                        @click="item.config.color = 'color'"
                      >
                        Color
                      </button>
                    </div>
                  </label>
                </div>

                <div class="field-row">
                  <label>
                    Copies
                    <div class="counter">
                      <button type="button" @click="changeCopies(item, -1)">-</button>
                      <input type="number" min="1" v-model.number="item.config.copies" />
                      <button type="button" @click="changeCopies(item, 1)">+</button>
                    </div>
                  </label>
                  <label>
                    N-up (shrink)
                    <select v-model.number="item.config.pagesPerSheet">
                      <option v-for="option in multipageOptions" :key="option" :value="option">
                        {{ option }} page(s) per sheet
                      </option>
                    </select>
                  </label>
                  <label>
                    Print range
                    <div class="range">
                      <div class="segmented">
                        <button
                          type="button"
                          :class="{ active: item.config.rangeType === 'all' }"
                          @click="setRangeType(item, 'all')"
                        >
                          Continuous pages
                        </button>
                        <button
                          type="button"
                          :class="{ active: item.config.rangeType === 'custom' }"
                          @click="setRangeType(item, 'custom')"
                        >
                          Specific pages
                        </button>
                      </div>
                      <div v-if="item.config.rangeType === 'custom'" class="range-inputs">
                        <input
                          type="number"
                          min="1"
                          v-model.number="item.config.pageFrom"
                          @blur="normalizeRange(item)"
                        />
                        <span>-</span>
                        <input
                          type="number"
                          min="1"
                          v-model.number="item.config.pageTo"
                          @blur="normalizeRange(item)"
                        />
                      </div>
                    </div>
                  </label>
                </div>
              </div>
            </article>
          </div>
        </section>

        <section class="form-section">
          <h2>Contact & pickup</h2>
          <p class="hint-text">System will auto-match an owner to process the job; collect with the order code.</p>
          <label>
            Contact name
            <input v-model="form.contactName" type="text" placeholder="e.g. Alex" required />
          </label>
          <label>
            Contact phone
            <input
              v-model="form.contactPhone"
              type="tel"
              required
              maxlength="11"
              pattern="^1[3-9]\\d{9}$"
              placeholder="11 digit mobile"
            />
          </label>
          <label>
            Pickup / delivery address
            <textarea
              v-model="form.contactAddress"
              rows="2"
              required
              placeholder="Please provide a detailed address"
            ></textarea>
          </label>
          <div class="delivery-options">
            <label class="delivery-item">
              <input type="radio" value="self_pickup" v-model="form.delivery" />
              <div>
                <strong>Pick up</strong>
                <span>Collect at store or agreed location with the order code</span>
              </div>
            </label>
            <label class="delivery-item">
              <input type="radio" value="delivery" v-model="form.delivery" />
              <div>
                <strong>Delivery</strong>
                <span>Owner will confirm delivery method and fee</span>
              </div>
            </label>
          </div>
          <label>
            Note
            <textarea v-model="form.note" rows="3" placeholder="Binding or sequencing instructions"></textarea>
          </label>
          <div v-if="currentOwner" class="owner-hint">
            <h3>Matched owner</h3>
            <p>Contact: {{ currentOwner.name }} / {{ currentOwner.phone }}</p>
            <p>Address: {{ ownerLocationLabel }}</p>
            <p v-if="currentOwner.supportDelivery">
              Delivery: ￥{{ formatCurrency(currentOwner.deliveryFee) }}
              <span v-if="currentOwner.deliveryThreshold">
                / free over ￥{{ formatCurrency(currentOwner.deliveryThreshold) }}
              </span>
              <span v-if="currentOwner.serviceRadiusKm">
                (within {{ currentOwner.serviceRadiusKm }} km)
              </span>
            </p>
          </div>
        </section>

        <section class="form-section summary">
          <h2>Confirm order</h2>
          <div class="summary-row">
            <span>File count</span>
            <strong>{{ printItems.length }}</strong>
          </div>
          <div class="summary-row">
            <span>Total copies</span>
            <strong>{{ totalCopies }}</strong>
          </div>
          <div class="summary-row">
            <span>Range</span>
            <strong>{{ rangeSummary }}</strong>
          </div>
          <p v-if="submitError" class="error">{{ submitError }}</p>
          <button class="submit-btn" type="submit" :disabled="submitting || !printItems.length || !form.contactAddress">
            {{ submitting ? 'Submitting...' : 'Confirm order' }}
          </button>
        </section>
      </form>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue';
import { useRouter } from 'vue-router';
import { fetchOwners } from '@/services/ownerService';
import { fetchPrinters } from '@/services/printerService';
import { submitOrder } from '@/services/orderService';

const router = useRouter();

const printers = ref([]);
const owners = ref([]);
const printItems = ref([]);
const submitting = ref(false);
const submitError = ref('');

const multipageOptions = [1, 2, 4, 6, 9];
const docPaperSizes = ['A4', 'A3'];
const photoPaperSizes = ['3-inch', '5-inch', '6-inch'];

const form = reactive({
  ownerId: '',
  printerId: '',
  delivery: 'self_pickup',
  note: '',
  contactName: '',
  contactPhone: '',
  contactAddress: ''
});

const ownerMap = computed(() => {
  const map = new Map();
  owners.value.forEach((owner) => map.set(owner.id, owner));
  return map;
});

const currentOwner = computed(() => {
  const id = Number(form.ownerId);
  return ownerMap.value.get(id);
});

const ownerLocationLabel = computed(
  () => currentOwner.value?.addressLine?.trim() || 'No address provided'
);

const totalCopies = computed(() =>
  printItems.value.reduce((sum, item) => sum + Math.max(1, item.config.copies || 1), 0)
);

const rangeSummary = computed(() => {
  if (!printItems.value.length) return 'Not set';
  const custom = printItems.value.filter((item) => item.config.rangeType === 'custom').length;
  if (custom === 0) return 'Continuous pages';
  if (custom === printItems.value.length) return 'Custom pages for all files';
  return `Custom pages for ${custom} file(s)`;
});

watch(
  () => printers.value,
  (list) => {
    if (!form.printerId && list.length) {
      assignPrinter(list[0]);
    }
  },
  { deep: true }
);

watch(
  () => form.printerId,
  (printerId) => {
    const printer = printers.value.find((item) => item.id === Number(printerId));
    if (printer) {
      form.ownerId = String(printer.ownerId);
    }
  }
);

function assignPrinter(printer) {
  if (!printer) return;
  form.printerId = String(printer.id);
  form.ownerId = String(printer.ownerId || '');
}

function isPhoto(file) {
  if (!file) return false;
  if (file.type?.startsWith('image/')) return true;
  const lower = file.name?.toLowerCase() || '';
  return ['.jpg', '.jpeg', '.png', '.gif'].some((ext) => lower.endsWith(ext));
}

function paperSizeOptions(item) {
  return isPhoto(item) ? photoPaperSizes : docPaperSizes;
}

function createItem(file) {
  const photo = isPhoto(file);
  return {
    id: `${Date.now()}-${Math.random().toString(16).slice(2)}`,
    file,
    name: file.name,
    size: file.size,
    type: file.type,
    config: {
      paperSize: photo ? '6-inch' : 'A4',
      paperCategory: photo ? 'photo' : 'plain',
      color: 'mono',
      copies: 1,
      pagesPerSheet: 1,
      rangeType: 'all',
      pageFrom: 1,
      pageTo: 1
    }
  };
}

function onFilesChange(event) {
  const files = Array.from(event.target.files || []);
  const items = files.map((file) => createItem(file));
  printItems.value = [...printItems.value, ...items];
  event.target.value = '';
}

function removeFile(id) {
  printItems.value = printItems.value.filter((item) => item.id !== id);
}

function changeCopies(item, delta) {
  const next = (item.config.copies || 1) + delta;
  item.config.copies = next < 1 ? 1 : next;
}

function setRangeType(item, type) {
  item.config.rangeType = type;
  if (type === 'all') {
    item.config.pageFrom = 1;
    item.config.pageTo = 1;
  }
}

function normalizeRange(item) {
  const from = Math.max(1, Number(item.config.pageFrom) || 1);
  const to = Math.max(from, Number(item.config.pageTo) || from);
  item.config.pageFrom = from;
  item.config.pageTo = to;
}

function formatSize(size) {
  if (!size && size !== 0) return '';
  if (size < 1024) return `${size} B`;
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`;
  return `${(size / (1024 * 1024)).toFixed(1)} MB`;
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

async function loadOptions() {
  try {
    const [printerRes, ownerRes] = await Promise.all([
      fetchPrinters({ page: 1, size: 100 }),
      fetchOwners({ page: 1, size: 100 })
    ]);
    printers.value = printerRes.records ?? [];
    owners.value = ownerRes.records ?? [];
    if (!form.printerId && printers.value.length) {
      assignPrinter(printers.value[0]);
    }
  } catch (err) {
    submitError.value = err?.message || 'Failed to load printers/owners, please retry later';
  }
}

function buildUserNote() {
  const base = form.note?.trim() || '';
  const detail = printItems.value
    .map((item, index) => {
      const cfg = item.config;
      const range =
        cfg.rangeType === 'custom'
          ? `pages ${cfg.pageFrom} - ${cfg.pageTo}`
          : 'continuous pages';
      return `${index + 1}. ${item.name} (${cfg.paperSize}/${
        cfg.paperCategory === 'photo' ? 'photo' : 'plain'
      }, ${cfg.color === 'color' ? 'color' : 'mono'}, ${cfg.pagesPerSheet}up, ${cfg.copies} copy, ${range})`;
    })
    .join('; ');
  return [base, detail].filter(Boolean).join('\n');
}

function estimateSubtotalPages() {
  if (!printItems.value.length) return 1;
  return printItems.value.reduce((sum, item) => {
    const cfg = item.config;
    const pages =
      cfg.rangeType === 'custom'
        ? Math.max(1, (cfg.pageTo || 1) - (cfg.pageFrom || 1) + 1)
        : 1;
    return sum + pages * Math.max(1, cfg.copies || 1);
  }, 0);
}

async function onSubmit() {
  if (!printItems.value.length) {
    submitError.value = 'Please upload at least one file';
    return;
  }
  if (!form.contactAddress.trim()) {
    submitError.value = 'Please fill pickup/delivery address';
    return;
  }
  if (!form.printerId) {
    submitError.value = 'No available printer for now, please retry later';
    return;
  }
  submitError.value = '';
  submitting.value = true;

  const payload = {
    ownerId: Number(form.ownerId) || null,
    printerId: Number(form.printerId) || null,
    paperType: printItems.value[0]?.config.paperSize || undefined,
    color: printItems.value[0]?.config.color === 'color' ? 'color' : 'mono',
    duplex: false,
    copies: printItems.value[0]?.config.copies || 1,
    subtotalPages: estimateSubtotalPages(),
    subtotalPrice: 0,
    delivery: form.delivery,
    deliveryFee: 0,
    totalPrice: 0,
    note: buildUserNote(),
    contactName: form.contactName.trim(),
    contactPhone: form.contactPhone.trim(),
    contactAddress: form.contactAddress.trim(),
    printItems: printItems.value.map((item) => ({
      name: item.name,
      paperSize: item.config.paperSize,
      paperCategory: item.config.paperCategory,
      color: item.config.color,
      copies: item.config.copies,
      pagesPerSheet: item.config.pagesPerSheet,
      rangeType: item.config.rangeType,
      pageFrom: item.config.pageFrom,
      pageTo: item.config.pageTo
    }))
  };

  try {
    const files = printItems.value.map((item) => item.file);
    const order = await submitOrder(payload, files);
    router.push({
      name: 'user-success',
      params: { orderId: order?.id ?? '' },
      query: { owner: order?.ownerId ?? form.ownerId }
    });
  } catch (err) {
    submitError.value = err?.response?.data?.msg || err?.message || 'Submit failed, please retry later';
  } finally {
    submitting.value = false;
  }
}

onMounted(loadOptions);
</script>

<style scoped>
.submit-shell {
  display: flex;
  justify-content: center;
  padding: 40px 32px;
}

.form-card {
  width: min(1120px, 100%);
  background: #fff;
  border-radius: 28px;
  padding: 40px;
  box-sizing: border-box;
  overflow: hidden;
  box-shadow: 0 28px 64px rgba(14, 116, 144, 0.16);
  display: flex;
  flex-direction: column;
  gap: 28px;
}

.form-header {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-header h1 {
  margin: 0;
  font-size: 2.2rem;
  color: #0f172a;
}

.form-header p {
  margin: 0;
  color: #475569;
}

.form-grid {
  display: grid;
  gap: 24px;
}

.form-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 20px;
  border: 1px solid rgba(148, 163, 184, 0.25);
  border-radius: 18px;
}

.form-section h2 {
  margin: 0;
  color: #0f172a;
}

.form-section label {
  display: flex;
  flex-direction: column;
  gap: 8px;
  color: #1f2937;
}

input,
select,
textarea {
  width: 100%;
  box-sizing: border-box;
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid rgba(148, 163, 184, 0.4);
  font-size: 1rem;
  font-family: inherit;
}

textarea {
  resize: vertical;
}

.field-row {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.file-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.file-card {
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 16px;
  padding: 14px;
  background: #f8fafc;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.file-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.file-meta small {
  display: block;
  color: #64748b;
  margin-top: 4px;
}

.link-btn {
  border: none;
  background: none;
  color: #2563eb;
  cursor: pointer;
  font-weight: 600;
}

.file-settings {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.segmented {
  display: inline-flex;
  background: #e2e8f0;
  border-radius: 999px;
  overflow: hidden;
}

.segmented button {
  border: none;
  background: transparent;
  padding: 8px 14px;
  cursor: pointer;
  color: #0f172a;
}

.segmented .active {
  background: #22c55e;
  color: #fff;
}

.counter {
  display: inline-flex;
  align-items: center;
  border: 1px solid rgba(148, 163, 184, 0.6);
  border-radius: 12px;
  overflow: hidden;
}

.counter button {
  width: 36px;
  border: none;
  background: #f1f5f9;
  cursor: pointer;
  font-weight: 700;
}

.counter input {
  width: 60px;
  text-align: center;
  border: none;
  border-left: 1px solid rgba(148, 163, 184, 0.4);
  border-right: 1px solid rgba(148, 163, 184, 0.4);
  padding: 10px 8px;
}

.range {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.range-inputs {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.range-inputs input {
  width: 90px;
}

.file-input {
  border: 1px dashed rgba(14, 116, 144, 0.4);
  border-radius: 18px;
  padding: 20px;
  text-align: center;
  cursor: pointer;
  color: #0f172a;
  font-weight: 600;
}

.file-input input {
  display: none;
}

.delivery-options {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.delivery-item {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  padding: 16px;
  border-radius: 16px;
  border: 1px solid rgba(14, 116, 144, 0.2);
  cursor: pointer;
}

.delivery-item strong {
  color: #0f172a;
}

.delivery-item span {
  display: block;
  color: #475569;
  font-size: 0.9rem;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #0f172a;
  font-size: 1rem;
}

.summary-row + .summary-row {
  margin-top: 12px;
}

.owner-hint {
  background: rgba(34, 197, 94, 0.12);
  border-radius: 16px;
  padding: 12px 16px;
  color: #166534;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.owner-hint h3 {
  margin: 0;
  font-size: 1rem;
}

.hint {
  margin: 0;
  color: #be123c;
}

.hint-text {
  color: #64748b;
  font-size: 0.9rem;
  margin: 0;
}

.error {
  margin: 12px 0 0;
  color: #dc2626;
  font-weight: 600;
}

.submit-btn {
  margin-top: 16px;
  width: 100%;
  padding: 14px;
  border-radius: 12px;
  border: none;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  color: #fff;
  font-size: 1.05rem;
  font-weight: 700;
  cursor: pointer;
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .form-card {
    padding: 20px;
    width: 100%;
  }
  .submit-shell {
    padding: 20px 16px 28px;
  }
}
</style>
