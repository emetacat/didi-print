<template>
  <section class="profile-card">
    <header class="profile-header">
      <div>
        <h1>店主资料</h1>
        <p class="subtitle">更新联系方式、地址以及配送信息。</p>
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
          店铺名称
          <input
            v-model.trim="form.name"
            type="text"
            required
            maxlength="50"
            placeholder="展示给学生的店铺名称"
          />
        </label>
        <label>
          登录手机号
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
            placeholder="请输入微信号 / QQ 号 / 备用手机号"
          />
        </label>
      </div>

      <label>
        店铺地址
        <textarea
          v-model.trim="form.addressLine"
          rows="3"
          required
          placeholder="请输入详细地址，方便用户联系"
        ></textarea>
      </label>

      <div class="field-grid">
        <label>
          服务范围（公里）
          <input
            v-model.number="form.serviceRadiusKm"
            type="number"
            min="0"
            step="0.1"
            placeholder="例如 3.0"
          />
        </label>
        <label class="checkbox">
          <input v-model="form.supportDelivery" type="checkbox" />
          <span>提供配送服务</span>
        </label>
      </div>

      <div class="field-grid" v-if="form.supportDelivery">
        <label>
          配送费用（元）
          <input
            v-model.number="form.deliveryFee"
            type="number"
            step="0.01"
            min="0"
            placeholder="例如 2.00"
          />
        </label>
        <label>
          免配送费阈值（元）
          <input
            v-model.number="form.deliveryThreshold"
            type="number"
            step="0.01"
            min="0"
            placeholder="达到多少金额可免配送费"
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
import { onMounted, reactive, ref } from 'vue';
import { useSessionStore } from '@/stores/sessionStore';
import { fetchOwnerProfile, updateOwnerProfile } from '@/services/ownerAuthService';

const session = useSessionStore();

const contactOptions = [
  { value: 'WECHAT', label: '微信' },
  { value: 'QQ', label: 'QQ' },
  { value: 'PHONE', label: '手机号' }
];

const loading = ref(false);
const saving = ref(false);
const errorMessage = ref('');
const successMessage = ref('');

const form = reactive({
  name: '',
  phone: '',
  contact: contactOptions[0].value,
  contactValue: '',
  addressLine: '',
  serviceRadiusKm: 0,
  supportDelivery: false,
  deliveryFee: 0,
  deliveryThreshold: 0
});

function applyProfile(profile) {
  form.name = profile?.name || '';
  form.phone = profile?.phone || '';
  form.contact = profile?.contact || contactOptions[0].value;
  form.contactValue = profile?.contactValue || '';
  form.addressLine = profile?.addressLine || '';
  form.serviceRadiusKm = Number(profile?.serviceRadiusKm ?? 0);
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
    errorMessage.value = err?.response?.data?.msg || err?.message || '获取资料失败';
  } finally {
    loading.value = false;
  }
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
    contact: form.contact,
    contactValue: form.contactValue.trim(),
    addressLine: form.addressLine.trim(),
    serviceRadiusKm: normalizedRadius(form.serviceRadiusKm),
    supportDelivery: Boolean(form.supportDelivery),
    deliveryFee: form.supportDelivery ? normalizedCurrency(form.deliveryFee) : 0,
    deliveryThreshold: form.supportDelivery ? normalizedCurrency(form.deliveryThreshold) : 0
  };
}

async function onSubmit() {
  if (!form.addressLine.trim()) {
    errorMessage.value = '请填写店铺地址';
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
select,
textarea {
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid rgba(148, 163, 184, 0.4);
  font-size: 1rem;
}

textarea {
  resize: vertical;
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
