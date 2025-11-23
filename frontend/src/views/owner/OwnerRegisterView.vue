<template>
  <section class="register-card">
    <h1>打印店主注册</h1>
    <p class="subtitle">填写联系方式与地址信息，提交后等待管理员审核即可。</p>

    <form class="register-form" @submit.prevent="onSubmit" novalidate>
      <div class="field-grid">
        <label>
          店铺名称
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
          登录手机号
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
            placeholder="至少 6 位，支持字母/数字/符号"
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
          placeholder="请输入详细地址，方便用户和管理员定位"
        ></textarea>
      </label>

      <div class="field-grid">
        <label>
          服务范围（公里）
          <input
            v-model.number="form.serviceRadiusKm"
            type="number"
            step="0.1"
            min="0"
            placeholder="例如 3.5"
          />
        </label>
        <label class="checkbox">
          <input v-model="form.supportDelivery" type="checkbox" />
          <span>支持配送服务</span>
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
            placeholder="例如 2.50"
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

      <p class="hint">提交后会自动创建店主管理账号，审核通过即可接单。</p>
      <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
      <p v-if="successMessage" class="success">{{ successMessage }}</p>

      <button type="submit" :disabled="submitting">
        {{ submitting ? '提交中...' : '提交注册' }}
      </button>
    </form>

    <router-link class="back-link" to="/owner/login">
      已有账号？点击登录
    </router-link>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue';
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

const form = reactive({
  name: '',
  phone: '',
  password: '',
  confirmPassword: '',
  contact: contactOptions[0].value,
  contactValue: '',
  addressLine: '',
  serviceRadiusKm: 0,
  supportDelivery: false,
  deliveryFee: 0,
  deliveryThreshold: 0
});

const submitting = ref(false);
const errorMessage = ref('');
const successMessage = ref('');

function onPhoneInput(event) {
  form.phone = event.target.value.replace(/\D/g, '').slice(0, 11);
}

function isPhoneValid() {
  return phonePattern.test(form.phone.trim());
}

function normalizedCurrency(value) {
  const num = Number(value);
  if (!Number.isFinite(num) || num < 0) {
    return 0;
  }
  return num;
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
    password: form.password,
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
  if (!form.name.trim()) {
    errorMessage.value = '请填写店铺名称';
    return;
  }
  if (!isPhoneValid()) {
    errorMessage.value = '请输入合法的 11 位手机号';
    return;
  }
  if (form.password.length < 6 || form.password.length > 64) {
    errorMessage.value = '密码长度需在 6-64 个字符之间';
    return;
  }
  if (form.password !== form.confirmPassword) {
    errorMessage.value = '两次输入的密码不一致';
    return;
  }
  if (!form.addressLine.trim()) {
    errorMessage.value = '请填写店铺地址';
    return;
  }

  submitting.value = true;
  errorMessage.value = '';
  successMessage.value = '';

  try {
    const response = await registerOwner(buildPayload());
    session.applyOwnerAuth(response);
    successMessage.value = '注册成功，正在跳转...';
    const redirect = route.query.redirect || { name: 'owner-orders' };
    router.replace(redirect);
  } catch (err) {
    errorMessage.value = err?.response?.data?.msg || err?.message || '注册失败，请稍后再试';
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

input:focus,
select:focus,
textarea:focus {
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
