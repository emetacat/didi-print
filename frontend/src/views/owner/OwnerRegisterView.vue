<template>
  <section class="register-card">
    <h1>机主注册</h1>
    <p class="subtitle">
      填写完整的联系方式与位置信息，提交后系统会自动完成登录。
    </p>

    <form class="register-form" @submit.prevent="onSubmit" novalidate>
      <div class="field-grid">
        <label>
          昵称 / 店铺名
          <input
            v-model.trim="form.name"
            type="text"
            required
            maxlength="50"
            placeholder="例如 小泉打印店"
            autocomplete="organization"
          />
        </label>
        <label>
          注册手机号
          <input
            v-model="form.phone"
            type="tel"
            required
            maxlength="11"
            inputmode="numeric"
            placeholder="请输入 11 位手机号"
            autocomplete="tel"
            @input="onPhoneInput"
          />
        </label>
      </div>

      <div class="field-grid">
        <label>
          登录密码
          <input
            v-model.trim="form.password"
            type="password"
            required
            minlength="6"
            maxlength="64"
            placeholder="至少 6 位，支持字母数字符号"
            autocomplete="new-password"
          />
        </label>
        <label>
          确认密码
          <input
            v-model.trim="form.confirmPassword"
            type="password"
            required
            minlength="6"
            maxlength="64"
            placeholder="再次输入登录密码"
            autocomplete="new-password"
          />
        </label>
      </div>

      <div class="field-grid">
        <label>
          联系方式
          <select v-model="form.contact">
            <option
              v-for="option in contactOptions"
              :key="option.value"
              :value="option.value"
            >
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
            placeholder="填写微信号 / QQ 号 / 备用手机号"
          />
        </label>
      </div>

      <fieldset class="dormitory-block">
        <legend>营业位置</legend>
        <div class="field-grid">
          <label>
            校区
            <select v-model="form.dormitory.area" required>
              <option value="" disabled>请选择校区</option>
              <option
                v-for="option in campusOptions"
                :key="option.value"
                :value="option.value"
              >
                {{ option.label }}
              </option>
            </select>
          </label>
          <label>
            片区
            <select v-model="form.dormitory.section" required>
              <option value="" disabled>请选择片区</option>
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
            <select
              v-model="form.dormitory.building"
              :disabled="buildingOptions.length === 0"
            >
              <option value="">
                {{ buildingOptions.length === 0 ? '无，留空即可' : '请选择楼栋' }}
              </option>
              <option
                v-for="option in buildingOptions"
                :key="option"
                :value="option"
              >
                {{ option }}
              </option>
            </select>
          </label>
          <label>
            房间号
            <input
              v-model="form.dormitory.roomNumber"
              type="text"
              inputmode="numeric"
              maxlength="3"
              required
              placeholder="例如 944"
              @input="onRoomNumberInput"
            />
            <small class="hint-text">只允许 3 位数字，首位不能为 0</small>
          </label>
        </div>
      </fieldset>

      <label class="checkbox">
        <input v-model="form.supportDelivery" type="checkbox" />
        <span>提供配送服务</span>
      </label>

      <div class="field-grid" v-if="form.supportDelivery">
        <label>
          配送费（元）
          <input
            v-model.number="form.deliveryFee"
            type="number"
            step="0.01"
            min="0"
            placeholder="例如 2.50"
          />
        </label>
        <label>
          起送金额（元）
          <input
            v-model.number="form.deliveryThreshold"
            type="number"
            step="0.01"
            min="0"
            placeholder="例如 10.00"
          />
        </label>
      </div>

      <p class="hint">注册完成后，将自动进入机主订单管理页面。</p>
      <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
      <p v-if="successMessage" class="success">{{ successMessage }}</p>

      <button type="submit" :disabled="submitting">
        {{ submitting ? '提交中…' : '提交注册' }}
      </button>
    </form>

    <router-link class="back-link" to="/owner/login">
      已有账号？前往登录
    </router-link>
  </section>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useSessionStore } from '@/stores/sessionStore';
import { registerOwner } from '@/services/ownerAuthService';

const router = useRouter();
const route = useRoute();
const session = useSessionStore();

const phonePattern = /^1[3-9]\d{9}$/;

const contactOptions = [
  { label: '微信', value: 'WECHAT' },
  { label: 'QQ', value: 'QQ' },
  { label: '手机号', value: 'PHONE' }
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

function createInitialForm() {
  const defaultArea = campusOptions[0]?.value ?? '';
  const defaultSection = sectionOptionMap[defaultArea]?.[0]?.value ?? '';
  const defaultBuilding = buildingOptionMap[defaultSection]?.[0] ?? '';
  return {
    name: '',
    phone: '',
    password: '',
    confirmPassword: '',
    contact: contactOptions[0].value,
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

const form = reactive(createInitialForm());
const submitting = ref(false);
const errorMessage = ref('');
const successMessage = ref('');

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
    if (!buildings.includes(form.dormitory.building)) {
      form.dormitory.building = buildings[0];
    }
  },
  { immediate: true }
);

function onPhoneInput(event) {
  form.phone = event.target.value.replace(/\D/g, '').slice(0, 11);
}

function onRoomNumberInput(event) {
  form.dormitory.roomNumber = event.target.value.replace(/\D/g, '').slice(0, 3);
}

function validateRoomNumber() {
  return /^[1-9][0-9]{2}$/.test(form.dormitory.roomNumber);
}

function isPhoneValid() {
  return phonePattern.test(form.phone.trim());
}

function buildPayload() {
  const deliveryFee = Number.isFinite(form.deliveryFee) ? Math.max(0, form.deliveryFee) : 0;
  const deliveryThreshold = Number.isFinite(form.deliveryThreshold)
    ? Math.max(0, form.deliveryThreshold)
    : 0;
  return {
    name: form.name.trim(),
    phone: form.phone.trim(),
    password: form.password,
    contact: form.contact,
    contactValue: form.contactValue.trim(),
    dormitory: {
      area: form.dormitory.area,
      section: form.dormitory.section,
      building: form.dormitory.building || null,
      roomNumber: form.dormitory.roomNumber
    },
    supportDelivery: Boolean(form.supportDelivery),
    deliveryFee: form.supportDelivery ? deliveryFee : 0,
    deliveryThreshold: form.supportDelivery ? deliveryThreshold : 0
  };
}

async function onSubmit() {
  if (!form.name.trim()) {
    errorMessage.value = '请填写机主昵称或店铺名';
    return;
  }
  if (!isPhoneValid()) {
    errorMessage.value = '请输入合法的 11 位大陆手机号';
    return;
  }
  if (form.password.length < 6 || form.password.length > 64) {
    errorMessage.value = '密码长度需在 6 到 64 个字符之间';
    return;
  }
  if (form.password !== form.confirmPassword) {
    errorMessage.value = '两次输入的密码不一致';
    return;
  }
  if (!validateRoomNumber()) {
    errorMessage.value = '请填写 3 位数字房间号，且首位不能为 0';
    return;
  }

  submitting.value = true;
  errorMessage.value = '';
  successMessage.value = '';

  try {
    const response = await registerOwner(buildPayload());
    session.applyOwnerAuth(response);
    successMessage.value = '注册成功，正在跳转至机主中心…';
    const redirect = route.query.redirect || { name: 'owner-orders' };
    router.replace(redirect);
  } catch (err) {
    errorMessage.value = err?.response?.data?.msg || err?.message || '注册失败，请稍后重试';
  } finally {
    submitting.value = false;
  }
}
</script>

<style scoped>
.register-card {
  width: min(720px, 100%);
  margin: 0 auto;
  background: #fff;
  border-radius: 28px;
  padding: 32px;
  box-shadow: 0 32px 60px rgba(37, 99, 235, 0.16);
  display: flex;
  flex-direction: column;
  gap: 24px;
}

h1 {
  margin: 0;
  font-size: 2rem;
  color: #111827;
}

.subtitle {
  margin: 0;
  color: #475569;
}

.register-form {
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
  font-weight: 600;
}

input,
select {
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid rgba(148, 163, 184, 0.4);
  font-size: 1rem;
  font-family: inherit;
}

input:focus,
select:focus {
  outline: none;
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.15);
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

.hint {
  margin: 0;
  font-size: 0.92rem;
  color: #64748b;
}

.error {
  margin: 0;
  color: #dc2626;
  font-weight: 600;
}

.success {
  margin: 0;
  color: #15803d;
  font-weight: 600;
}

button {
  align-self: center;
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

.back-link {
  text-align: center;
  color: #2563eb;
  font-weight: 600;
  text-decoration: none;
}

@media (max-width: 640px) {
  .register-card {
    padding: 24px 20px;
  }
}
</style>
