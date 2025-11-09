<template>
  <section class="login-wrapper">
    <div class="login-card">
      <h1>管理员登录</h1>
      <p class="subtitle">
        使用后台管理员账号进入管理系统，所有操作都会自动记录，请妥善保管账号密码。
      </p>
      <form class="login-form" @submit.prevent="onSubmit">
        <label>
          用户名
          <input v-model="form.username" type="text" required placeholder="例如 admin" autocomplete="username" />
        </label>
        <label>
          密码
          <input
            v-model="form.password"
            type="password"
            required
            placeholder="请输入密码"
            autocomplete="current-password"
          />
        </label>
        <div class="remember-row">
          <label class="remember-checkbox">
            <input v-model="rememberPassword" type="checkbox" />
            记住密码（仅本机自动填充）
          </label>
        </div>
        <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
        <button type="submit" :disabled="submitting">
          {{ submitting ? '验证中...' : '登录后台' }}
        </button>
      </form>
    </div>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref, watchEffect, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useSessionStore } from '@/stores/sessionStore';
import { loginAdmin } from '@/services/adminAuthService';

const router = useRouter();
const route = useRoute();
const session = useSessionStore();

const form = reactive({
  username: '',
  password: ''
});

const submitting = ref(false);
const errorMessage = ref('');
const rememberPassword = ref(false);

const CREDENTIAL_KEY = 'didi-print-admin-credential';

function encode(value) {
  try {
    return btoa(encodeURIComponent(value));
  } catch (err) {
    console.warn('encode credential failed', err);
    return value;
  }
}

function decode(value) {
  if (!value) return '';
  try {
    return decodeURIComponent(atob(value));
  } catch (err) {
    console.warn('decode credential failed', err);
    return value;
  }
}

function loadCredential() {
  if (typeof window === 'undefined') return null;
  try {
    const raw = localStorage.getItem(CREDENTIAL_KEY);
    if (!raw) {
      return null;
    }
    const parsed = JSON.parse(raw);
    return {
      username: parsed?.username || '',
      password: parsed?.rememberPassword ? decode(parsed?.password || '') : '',
      rememberPassword: Boolean(parsed?.rememberPassword)
    };
  } catch (err) {
    console.warn('读取管理员凭据失败', err);
    return null;
  }
}

function saveCredential({ username, password, remember }) {
  if (typeof window === 'undefined') return;
  try {
    const payload = {
      username: username || '',
      rememberPassword: Boolean(remember),
      password: remember && password ? encode(password) : ''
    };
    localStorage.setItem(CREDENTIAL_KEY, JSON.stringify(payload));
  } catch (err) {
    console.warn('写入管理员凭据失败', err);
  }
}

onMounted(() => {
  const saved = loadCredential();
  if (saved) {
    form.username = saved.username || '';
    if (saved.rememberPassword && saved.password) {
      form.password = saved.password;
      rememberPassword.value = true;
    }
  }
});

watchEffect(() => {
  if (session.isAuthenticated && session.role === 'admin') {
    router.replace({ name: 'admin-dashboard' });
  }
});

watch(rememberPassword, (next) => {
  saveCredential({
    username: form.username.trim(),
    password: next ? form.password : '',
    remember: next
  });
});

watch(
  () => form.username,
  (next) => {
    saveCredential({
      username: next.trim(),
      password: rememberPassword.value ? form.password : '',
      remember: rememberPassword.value
    });
  }
);

watch(
  () => form.password,
  (next) => {
    if (!rememberPassword.value) return;
    saveCredential({
      username: form.username.trim(),
      password: next,
      remember: true
    });
  }
);

async function onSubmit() {
  submitting.value = true;
  errorMessage.value = '';
  try {
    const payload = {
      username: form.username.trim(),
      password: form.password
    };
    const result = await loginAdmin(payload);
    session.setSession(
      {
        token: result?.token || '',
        role: 'admin',
        profile: {
          id: result?.id ?? null,
          username: result?.username ?? payload.username,
          createdAt: result?.createdAt ?? null
        }
      },
      { persist: false }
    );

    saveCredential({
      username: payload.username,
      password: payload.password,
      remember: rememberPassword.value
    });

    const redirect = route.query.redirect || { name: 'admin-dashboard' };
    router.replace(redirect);
  } catch (err) {
    const raw = err?.message || '';
    const normalized = typeof raw === 'string' ? raw.toLowerCase() : '';
    if (normalized.includes('invalid username or password')) {
      errorMessage.value = '账号或密码不正确，请重试。';
    } else if (normalized.includes('forbidden')) {
      errorMessage.value = '当前凭据无权限访问，请联系系统管理员。';
    } else {
      errorMessage.value = raw || '登录失败，请稍后再试。';
    }
  } finally {
    submitting.value = false;
  }
}
</script>

<style scoped>
.login-wrapper {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #1e3a8a, #2563eb);
  padding: 32px 16px;
}

.login-card {
  width: min(420px, 100%);
  background: #fff;
  border-radius: 24px;
  padding: 32px;
  box-shadow: 0 32px 60px rgba(15, 23, 42, 0.22);
}

h1 {
  margin: 0;
  font-size: 1.9rem;
  color: #111827;
}

.subtitle {
  margin-top: 8px;
  color: #4b5563;
}

.login-form {
  margin-top: 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

label {
  display: flex;
  flex-direction: column;
  gap: 8px;
  color: #1f2937;
}

input[type='text'],
input[type='password'] {
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid rgba(148, 163, 184, 0.4);
  font-size: 1rem;
  font-family: inherit;
}

.remember-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.9rem;
  color: #475569;
}

.remember-checkbox {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  user-select: none;
}

.error {
  color: #dc2626;
  font-weight: 600;
}

button {
  margin-top: 12px;
  padding: 12px 18px;
  border-radius: 12px;
  border: none;
  background: linear-gradient(135deg, #2563eb, #4f46e5);
  color: #fff;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.15s ease;
}

button:hover {
  transform: translateY(-1px);
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}
</style>
