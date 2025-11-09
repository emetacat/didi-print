<template>
  <section class="login-card">
    <h1>机主登录</h1>
    <p class="subtitle">使用注册手机号与密码登录机主中心。</p>

    <form class="login-form" @submit.prevent="onSubmit" novalidate>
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
      <label>
        登录密码
        <input
          v-model.trim="form.password"
          type="password"
          required
          minlength="6"
          maxlength="64"
          placeholder="请输入登录密码"
          autocomplete="current-password"
        />
      </label>
      <p class="hint">提示：如忘记密码，请联系管理员或客服协助重置。</p>
      <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
      <button type="submit" :disabled="submitting">
        {{ submitting ? '正在登录…' : '登录' }}
      </button>
    </form>

    <router-link class="register-link" to="/owner/register">
      还没有账号？立即注册
    </router-link>
  </section>
</template>

<script setup>
import { reactive, ref, watchEffect } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useSessionStore } from '@/stores/sessionStore';
import { loginOwner } from '@/services/ownerAuthService';

const router = useRouter();
const route = useRoute();
const session = useSessionStore();

const phonePattern = /^1[3-9]\d{9}$/;

const form = reactive({
  phone: '',
  password: ''
});

const submitting = ref(false);
const errorMessage = ref('');

watchEffect(() => {
  if (session.isAuthenticated && session.role === 'owner') {
    router.replace({ name: 'owner-orders' });
  }
});

function onPhoneInput(event) {
  form.phone = event.target.value.replace(/\D/g, '').slice(0, 11);
}

function isPhoneValid() {
  return phonePattern.test(form.phone.trim());
}

async function onSubmit() {
  if (!isPhoneValid()) {
    errorMessage.value = '请输入合法的 11 位大陆手机号';
    return;
  }
  if (!form.password) {
    errorMessage.value = '请填写登录密码';
    return;
  }

  submitting.value = true;
  errorMessage.value = '';

  try {
    const response = await loginOwner({
      phone: form.phone.trim(),
      password: form.password
    });
    session.applyOwnerAuth(response);
    const target = route.query.redirect || { name: 'owner-orders' };
    router.replace(target);
  } catch (err) {
    errorMessage.value = err?.response?.data?.msg || err?.message || '登录失败';
  } finally {
    submitting.value = false;
  }
}
</script>

<style scoped>
.login-card {
  width: min(420px, 100%);
  margin: 0 auto;
  background: #fff;
  border-radius: 24px;
  padding: 32px;
  box-shadow: 0 24px 48px rgba(37, 99, 235, 0.16);
  display: flex;
  flex-direction: column;
  gap: 20px;
}

h1 {
  margin: 0;
  font-size: 1.8rem;
  color: #111827;
}

.subtitle {
  margin-top: -8px;
  color: #475569;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

label {
  display: flex;
  flex-direction: column;
  gap: 8px;
  color: #1f2937;
  font-weight: 600;
}

input {
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid rgba(148, 163, 184, 0.4);
  font-size: 1rem;
}

input:focus {
  outline: none;
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.15);
}

.hint {
  margin: 0;
  font-size: 0.9rem;
  color: #64748b;
}

.error {
  margin: 0;
  color: #dc2626;
  font-weight: 600;
}

button {
  margin-top: 12px;
  padding: 12px 18px;
  border-radius: 12px;
  border: none;
  background: linear-gradient(135deg, #2563eb, #3b82f6);
  color: #fff;
  font-weight: 600;
  cursor: pointer;
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.register-link {
  text-align: center;
  color: #2563eb;
  font-weight: 600;
  text-decoration: none;
}
</style>
