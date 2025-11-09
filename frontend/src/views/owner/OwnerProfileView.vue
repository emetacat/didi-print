<template>
  <section class="profile-card">
    <header class="profile-header">
      <div>
        <h1>资料设置</h1>
        <p class="subtitle">更新联系信息、宿舍位置以及配送服务配置。</p>
      </div>
      <button class="refresh" :disabled="loading" @click="loadProfile">
        {{ loading ? '刷新中...' : '刷新资料' }}
      </button>
    </header>

    <section v-if="errorMessage" class="error">{{ errorMessage }}</section>
    <section v-if="successMessage" class="success">{{ successMessage }}</section>

    <form v-if="!loading" class="profile-form" @submit.prevent="onSubmit">
      <div class="field-grid">
        <label>
          昵称 / 店铺名
          <input
            v-model.trim="form.name"
            type="text"
            required
            maxlength="50"
            placeholder="用于展示给下单用户"
          />
        </label>
        <label>
          注册手机号
          <input v-model="form.phone" type="tel" readonly />
        </label>
      </div>

      <div class="field-grid">
        <label>
          联系方式
          <select v-model="form.contact">
            <option v-for="option in contactOptions" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
        </label>
        <label>
          联系账号
          <input
            v-model.trim="form.contactValue"
            type="text"
            required
            maxlength="100"
            placeholder="请填写微信号 / QQ 号 / 备用手机号"
          />
        </label>
      </div>

      <fieldset class="dormitory-block">
        <legend>宿舍位置</legend>
        <div class="field-grid">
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
        <div class="field-grid">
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
        </div>
      </fieldset>

      <label class="checkbox">
        <input v-model="form.supportDelivery" type="checkbox" />
        <span>支持配送服务</span>
      </label>

      <div class="field-grid" v-if="form.supportDelivery">
        <label>
          配送费用（元）
          <input
            v-model.number="form.deliveryFee"
            type="number"
            step="0.01"
            min="0"
            placeholder="例如 2.50"
          />
        </label>
        <label>
          配送门槛（元）
          <input
            v-model.number="form.deliveryThreshold"
            type="number"
            step="0.01"
            min="0"
            placeholder="满多少可配送"
          />
        </label>
      </div>

      <div class="actions">
        <button type="submit" :disabled="saving">
          {{ saving ? '保存中...' : '保存修改' }}
        </button>
      </div>
    </form>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue';
import { useSessionStore } from '@/stores/sessionStore';
import { fetchOwnerProfile, updateOwnerProfile } from '@/services/ownerAuthService';

const session = useSessionStore();

const contactOptions = [
  { value: 'WECHAT', label: '微信' },
  { value: 'QQ', label: 'QQ' },
  { value: 'PHONE', label: '手机' }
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

const loading = ref(false);
const saving = ref(false);
const errorMessage = ref('');
const successMessage = ref('');
const form = reactive(createEmptyForm());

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
  return {
    name: '',
    phone: '',
    contact: contactOptions[0].value,
    contactValue: '',
    dormitory: {
      area: campusOptions[0]?.value ?? '',
      section: sectionOptionMap[campusOptions[0]?.value ?? '']?.[0]?.value ?? '',
      building: '',
      roomNumber: ''
    },
    supportDelivery: false,
    deliveryFee: 0,
    deliveryThreshold: 0
  };
}

function applyProfile(profile) {
  form.name = profile?.name || '';
  form.phone = profile?.phone || '';
  form.contact = profile?.contact || contactOptions[0].value;
  form.contactValue = profile?.contactValue || '';
  const dormitory = profile?.dormitory || {
    area: null,
    section: null,
    building: null,
    roomNumber: null
  };
  form.dormitory.area = dormitory.area || campusOptions[0]?.value || '';
  form.dormitory.section =
    dormitory.section ||
    sectionOptionMap[form.dormitory.area]?.[0]?.value ||
    '';
  form.dormitory.building = dormitory.building || '';
  form.dormitory.roomNumber = dormitory.roomNumber || '';
  form.supportDelivery = Boolean(profile?.supportDelivery);
  form.deliveryFee = Number(profile?.deliveryFee ?? 0);
  form.deliveryThreshold = Number(profile?.deliveryThreshold ?? 0);
}

async function loadProfile() {
  loading.value = true;
  errorMessage.value = '';
  successMessage.value = '';
  try {
    const profile = await fetchOwnerProfile();
    applyProfile(profile);
    session.patchProfile(profile);
  } catch (err) {
    errorMessage.value = err?.response?.data?.msg || err?.message || '加载资料失败';
  } finally {
    loading.value = false;
  }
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
    contact: form.contact,
    contactValue: form.contactValue.trim(),
    dormitory: {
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

async function onSubmit() {
  if (!validateRoomNumber()) {
    errorMessage.value = '请正确填写 3 位宿舍号（不能以 0 开头）';
    return;
  }
  saving.value = true;
  errorMessage.value = '';
  successMessage.value = '';
  try {
    const profile = await updateOwnerProfile(buildPayload());
    applyProfile(profile);
    session.patchProfile(profile);
    successMessage.value = '资料更新成功';
  } catch (err) {
    errorMessage.value = err?.response?.data?.msg || err?.message || '资料更新失败';
  } finally {
    saving.value = false;
  }
}

onMounted(loadProfile);
</script>

<style scoped>
.profile-card {
  width: min(860px, 100%);
  margin: 0 auto;
  background: #fff;
  border-radius: 28px;
  padding: 32px;
  box-shadow: 0 32px 60px rgba(2, 132, 199, 0.16);
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.profile-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
}

h1 {
  margin: 0;
  font-size: 2rem;
  color: #0f172a;
}

.subtitle {
  margin: 8px 0 0;
  color: #475569;
}

.refresh {
  align-self: flex-start;
  padding: 10px 20px;
  border-radius: 12px;
  border: none;
  background: rgba(37, 99, 235, 0.12);
  color: #1d4ed8;
  font-weight: 600;
  cursor: pointer;
}

.profile-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.field-grid {
  display: grid;
  gap: 16px;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
}

label {
  display: flex;
  flex-direction: column;
  gap: 8px;
  color: #1f2937;
}

input,
select {
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid rgba(148, 163, 184, 0.4);
  font-size: 1rem;
}

input[readonly] {
  background: rgba(226, 232, 240, 0.4);
  color: #475569;
}

.checkbox {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 600;
  color: #1f2937;
}

.checkbox input {
  width: 18px;
  height: 18px;
}

.dormitory-block {
  border: 1px solid rgba(148, 163, 184, 0.25);
  border-radius: 16px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.dormitory-block legend {
  font-weight: 600;
  padding: 0 8px;
  color: #1f2937;
}

.hint-text {
  color: #64748b;
  font-size: 0.82rem;
}

.actions {
  display: flex;
  justify-content: flex-start;
}

button[type='submit'] {
  padding: 12px 22px;
  border-radius: 14px;
  border: none;
  background: linear-gradient(135deg, #2563eb, #3b82f6);
  color: #fff;
  font-weight: 600;
  cursor: pointer;
}

button:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.error {
  background: rgba(239, 68, 68, 0.12);
  border-radius: 16px;
  padding: 14px 18px;
  color: #b91c1c;
}

.success {
  background: rgba(34, 197, 94, 0.12);
  border-radius: 16px;
  padding: 14px 18px;
  color: #16a34a;
}

@media (max-width: 640px) {
  .profile-card {
    padding: 24px 20px;
  }
  .profile-header {
    flex-direction: column;
    align-items: stretch;
  }
  .refresh {
    width: 100%;
  }
}
</style>
