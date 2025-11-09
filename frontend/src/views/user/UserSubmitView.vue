<template>
  <section class="submit-shell">
    <div class="form-card">
      <header class="form-header">
        <h1>提交打印订单</h1>
        <p>上传文件、填写联系人和宿舍信息，选择配送或自取方式即可提交。</p>
      </header>

      <form class="form-grid" @submit.prevent="onSubmit">
        <section class="form-section">
          <h2>选择打印机</h2>
          <label>
            打印设备
            <select v-model="form.printerId" required>
              <option value="" disabled>请选择打印机</option>
              <option v-for="printer in printers" :key="printer.id" :value="String(printer.id)">
                {{ printer.brand }} {{ printer.model }}（店主 #{{ printer.ownerId }}）
              </option>
            </select>
          </label>
          <label>
            纸张规格
            <input v-model="form.paperType" type="text" placeholder="例如 A4 / A3" />
          </label>
          <div class="field-group">
            <label class="inline">
              <input type="checkbox" v-model="form.duplex" />
              双面打印
            </label>
            <label class="inline">
              <input type="checkbox" v-model="form.color" true-value="color" false-value="mono" />
              彩色打印
            </label>
          </div>
          <div v-if="currentOwner" class="owner-hint">
            <h3>店主信息</h3>
            <p>联系人：{{ currentOwner.name }}（{{ currentOwner.phone }}）</p>
            <p>宿舍：{{ ownerDormitoryLabel }}</p>
          </div>
        </section>

        <section class="form-section">
          <h2>打印明细</h2>
          <div class="field-row">
            <label>
              页数
              <input v-model.number="form.subtotalPages" type="number" min="1" required />
            </label>
            <label>
              份数
              <input v-model.number="form.copies" type="number" min="1" required />
            </label>
          </div>
          <label>
            备注
            <textarea
              v-model="form.note"
              rows="3"
              placeholder="填写装订、裁切等额外需求"
            ></textarea>
          </label>
        </section>

        <section class="form-section">
          <h2>联系人与宿舍</h2>
          <label>
            联系人
            <input v-model="form.contactName" type="text" placeholder="例如 李同学" required />
          </label>
          <label>
            联系电话
            <input
              v-model="form.contactPhone"
              type="tel"
              required
              maxlength="11"
              pattern="^1[3-9]\\d{9}$"
              placeholder="11 位手机号"
            />
          </label>

          <fieldset class="dormitory-block">
            <legend>宿舍位置</legend>
            <div class="field-row narrow">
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
            </div>
            <div class="field-row narrow">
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
                <small class="hint">请输入 3 位数字，首位不能为 0</small>
              </label>
            </div>
          </fieldset>
        </section>

        <section class="form-section">
          <h2>文件上传</h2>
          <label class="file-input">
            <input
              type="file"
              accept=".pdf,.doc,.docx,.ppt,.pptx,.jpg,.jpeg,.png"
              @change="onFileChange"
            />
            <span v-if="fileName">{{ fileName }}</span>
            <span v-else>请选择文件，单个文件不超过 30 MB</span>
          </label>
        </section>

        <section class="form-section">
          <h2>交付方式</h2>
          <div class="delivery-options">
            <label class="delivery-item">
              <input type="radio" value="self_pickup" v-model="form.delivery" />
              <div>
                <strong>自取</strong>
                <span>到店主宿舍门口或双方约定地点领取</span>
              </div>
            </label>
            <label
              v-if="currentOwner?.supportDelivery"
              class="delivery-item"
            >
              <input type="radio" value="delivery" v-model="form.delivery" />
              <div>
                <strong>配送上门</strong>
                <span>+￥{{ deliveryFeeText }}（满￥{{ deliveryThresholdText }} 可约配送）</span>
              </div>
            </label>
          </div>
          <ul v-if="policyMessages.length" class="policy-hints">
            <li v-for="(msg, index) in policyMessages" :key="index">{{ msg }}</li>
          </ul>
        </section>

        <section class="form-section summary">
          <h2>费用预览</h2>
          <div class="summary-row">
            <span>打印费用</span>
            <strong>￥{{ subtotalPriceText }}</strong>
          </div>
          <div class="summary-row">
            <span>配送费用</span>
            <strong>￥{{ deliveryChargeText }}</strong>
          </div>
          <div class="summary-row total">
            <span>合计</span>
            <strong>￥{{ totalPriceText }}</strong>
          </div>
          <p v-if="!file" class="hint">请先上传待打印文件</p>
          <p v-if="submitError" class="error">{{ submitError }}</p>
          <button class="submit-btn" type="submit" :disabled="submitting || !file">
            {{ submitting ? '提交中...' : '确认提交订单' }}
          </button>
        </section>
      </form>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue';
import { useRouter } from 'vue-router';
import { fetchPrinters } from '@/services/printerService';
import { fetchOwners } from '@/services/ownerService';
import { submitOrder } from '@/services/orderService';

const router = useRouter();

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

const printers = ref([]);
const owners = ref([]);
const file = ref(null);
const fileName = ref('');
const submitting = ref(false);
const submitError = ref('');

const form = reactive(createInitialForm());

const ownerMap = computed(() => {
  const map = new Map();
  owners.value.forEach((owner) => {
    map.set(owner.id, owner);
  });
  return map;
});

const currentPrinter = computed(() => {
  const id = Number(form.printerId);
  return printers.value.find((printer) => printer.id === id);
});

const currentOwner = computed(() => {
  const id = Number(form.ownerId);
  return ownerMap.value.get(id);
});

const sectionOptions = computed(() => sectionOptionMap[form.dormitory.area] ?? []);
const buildingOptions = computed(() => {
  const base = buildingOptionMap[form.dormitory.section] ?? [];
  const list = [...base];
  if (form.dormitory.building && !list.includes(form.dormitory.building)) {
    list.push(form.dormitory.building);
  }
  return list;
});

const ownerDormitoryLabel = computed(() =>
  formatDormitory(currentOwner.value?.dormitorySelection)
);

const pricePerPage = computed(() => {
  if (!currentPrinter.value) return 0;
  const key = form.color === 'color' ? 'colorPrice' : 'blackPrice';
  return Number(currentPrinter.value[key] ?? 0);
});

const subtotalPrice = computed(() => {
  const pages = Number(form.subtotalPages) || 0;
  const copies = Number(form.copies) || 0;
  return +(pricePerPage.value * pages * copies).toFixed(2);
});

const deliveryFee = computed(() => {
  if (form.delivery !== 'delivery' || !currentOwner.value?.supportDelivery) return 0;
  return Number(currentOwner.value.deliveryFee ?? 0);
});

const totalPrice = computed(() => +(subtotalPrice.value + deliveryFee.value).toFixed(2));

const subtotalPriceText = computed(() => subtotalPrice.value.toFixed(2));
const deliveryChargeText = computed(() => deliveryFee.value.toFixed(2));
const totalPriceText = computed(() => totalPrice.value.toFixed(2));

const deliveryFeeText = computed(() =>
  currentOwner.value ? Number(currentOwner.value.deliveryFee ?? 0).toFixed(2) : '0.00'
);
const deliveryThresholdText = computed(() =>
  currentOwner.value ? Number(currentOwner.value.deliveryThreshold ?? 0).toFixed(2) : '0.00'
);

const crossGender = computed(() => {
  const userGender = determineGender(form.dormitory);
  const ownerGender = determineGender(currentOwner.value?.dormitorySelection);
  return (
    userGender !== 'UNKNOWN' &&
    ownerGender !== 'UNKNOWN' &&
    userGender !== ownerGender
  );
});

const policyMessages = computed(() => {
  if (!crossGender.value) return [];
  const messages = [];
  if (form.delivery === 'delivery') {
    messages.push('跨性别配送仅支持送至宿舍大门口，不可进入寝室。');
  } else if (form.delivery === 'self_pickup') {
    messages.push(
      '跨性别自取仅可在店主宿舍楼下约定时间取件，逾期损坏或丢失由取件人自行负责；预约时间内若发生问题由店主全额退款并免费补印。'
    );
  } else {
    messages.push('跨性别交付请在宿舍大门口完成，避免进入寝室。');
  }
  return messages;
});

watch(
  () => form.printerId,
  (printerId) => {
    const printer = printers.value.find((item) => item.id === Number(printerId));
    if (printer) {
      form.ownerId = String(printer.ownerId);
    } else {
      form.ownerId = '';
    }
  }
);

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
  },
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
  },
  { immediate: true }
);

function createInitialForm() {
  const defaultArea = campusOptions[0]?.value ?? '';
  const defaultSection = sectionOptionMap[defaultArea]?.[0]?.value ?? '';
  const defaultBuilding = buildingOptionMap[defaultSection]?.[0] ?? '';
  return {
    ownerId: '',
    printerId: '',
    paperType: 'A4',
    color: 'mono',
    duplex: false,
    copies: 1,
    subtotalPages: 1,
    delivery: 'self_pickup',
    note: '',
    contactName: '',
    contactPhone: '',
    dormitory: {
      area: defaultArea,
      section: defaultSection,
      building: defaultBuilding,
      roomNumber: ''
    }
  };
}

function determineGender(selection) {
  if (!selection || !selection.section) return 'UNKNOWN';
  if (selection.section.includes('男')) return 'MALE';
  if (selection.section.includes('女')) return 'FEMALE';
  return 'UNKNOWN';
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

function onRoomNumberInput(event) {
  form.dormitory.roomNumber = event.target.value.replace(/\D/g, '').slice(0, 3);
}

function onFileChange(event) {
  const [selected] = event.target.files;
  file.value = selected || null;
  fileName.value = selected ? selected.name : '';
}

async function loadOptions() {
  try {
    const [printerRes, ownerRes] = await Promise.all([
      fetchPrinters({ page: 1, size: 100 }),
      fetchOwners({ page: 1, size: 100 })
    ]);
    printers.value = printerRes.records ?? [];
    owners.value = (ownerRes.records ?? []).map((record) => ({
      ...record,
      dormitorySelection: record.dormitorySelection || null
    }));
  } catch (err) {
    submitError.value = err?.message || '加载打印资源失败，请稍后再试';
  }
}

function buildUserNote() {
  return form.note?.trim() || undefined;
}

function validateRoomNumber() {
  return /^[1-9][0-9]{2}$/.test(form.dormitory.roomNumber);
}

async function onSubmit() {
  if (!currentPrinter.value || !currentOwner.value) {
    submitError.value = '请选择打印设备';
    return;
  }
  if (!validateRoomNumber()) {
    submitError.value = '请正确填写 3 位宿舍号（不能以 0 开头）';
    return;
  }
  if (!file.value) {
    submitError.value = '请上传待打印文件';
    return;
  }
  submitError.value = '';
  submitting.value = true;

  const payload = {
    ownerId: Number(form.ownerId),
    printerId: Number(form.printerId),
    paperType: form.paperType || undefined,
    color: form.color === 'color' ? 'color' : 'mono',
    duplex: Boolean(form.duplex),
    copies: Number(form.copies),
    subtotalPages: Number(form.subtotalPages),
    subtotalPrice: subtotalPrice.value,
    delivery: form.delivery,
    deliveryFee: deliveryFee.value,
    totalPrice: totalPrice.value,
    note: buildUserNote(),
    contactName: form.contactName.trim(),
    contactPhone: form.contactPhone.trim(),
    dormitory: {
      area: form.dormitory.area,
      section: form.dormitory.section,
      building: form.dormitory.building || null,
      roomNumber: form.dormitory.roomNumber
    }
  };

  try {
    const order = await submitOrder(payload, file.value);
    router.push({
      name: 'user-success',
      params: { orderId: order?.id ?? '' },
      query: { owner: order?.ownerId ?? form.ownerId }
    });
  } catch (err) {
    submitError.value = err?.response?.data?.msg || err?.message || '提交失败，请稍后再试';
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
  padding: 24px;
}

.form-card {
  width: min(940px, 100%);
  background: #fff;
  border-radius: 28px;
  padding: 32px;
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
  font-size: 1.25rem;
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
}

.field-row.narrow {
  gap: 14px;
}

.field-group {
  display: flex;
  gap: 20px;
}

.field-group .inline {
  flex-direction: row;
  align-items: center;
  gap: 10px;
}

.owner-hint {
  background: rgba(59, 130, 246, 0.1);
  border-radius: 16px;
  padding: 12px 16px;
  color: #1e3a8a;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.owner-hint h3 {
  margin: 0;
  font-size: 1rem;
}

.dormitory-block {
  border: 1px dashed rgba(14, 116, 144, 0.3);
  border-radius: 16px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.dormitory-block legend {
  font-weight: 600;
  padding: 0 6px;
}

.hint {
  margin: 0;
  color: #be123c;
}

.hint-text {
  color: #64748b;
  font-size: 0.82rem;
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

.policy-hints {
  margin: 0;
  padding-left: 20px;
  color: #b91c1c;
  font-size: 0.92rem;
}

.summary {
  background: rgba(14, 165, 233, 0.08);
  border-radius: 16px;
  padding: 20px;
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

.summary-row.total {
  font-size: 1.2rem;
  font-weight: 700;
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
    padding: 24px;
  }
  .field-row {
    flex-direction: column;
  }
  .field-group {
    flex-direction: column;
  }
}
</style>
