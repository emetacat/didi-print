import { defineStore } from 'pinia';

const STORAGE_KEY = 'didi-print-session';

function loadFromStorage() {
  if (typeof window === 'undefined') {
    return { token: '', role: '', profile: null };
  }
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      return { token: '', role: '', profile: null };
    }
    const parsed = JSON.parse(raw);
    return {
      token: parsed?.token || '',
      role: parsed?.role || '',
      profile: parsed?.profile || null
    };
  } catch (err) {
    console.warn('读取会话信息失败', err);
    return { token: '', role: '', profile: null };
  }
}

function persist(payload) {
  if (typeof window === 'undefined') return;
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(payload));
  } catch (err) {
    console.warn('写入会话失败', err);
  }
}

function removePersistedSession() {
  if (typeof window === 'undefined') return;
  try {
    localStorage.removeItem(STORAGE_KEY);
  } catch (err) {
    console.warn('移除会话失败', err);
  }
}

export const useSessionStore = defineStore('session', {
  state: () => loadFromStorage(),
  getters: {
    isAuthenticated: (state) => Boolean(state.token)
  },
  actions: {
    setSession(payload, options = {}) {
      const persistSession = options?.persist ?? true;
      this.token = payload?.token || '';
      this.role = payload?.role || '';
      this.profile = payload?.profile || null;
      if (persistSession) {
        persist({ token: this.token, role: this.role, profile: this.profile });
      } else {
        removePersistedSession();
      }
    },
    clear() {
      this.token = '';
      this.role = '';
      this.profile = null;
      removePersistedSession();
    },
    applyOwnerAuth(authResponse) {
      if (!authResponse) {
        throw new Error('missing auth response');
      }
      const { token, ...profile } = authResponse;
      this.setSession({
        token: token || '',
        role: 'owner',
        profile
      });
    },
    applyUserAuth(authResponse) {
      if (!authResponse) {
        throw new Error('missing auth response');
      }
      const { token, ...profile } = authResponse;
      this.setSession({
        token: token || '',
        role: 'user',
        profile
      });
    },
    patchProfile(partial) {
      if (!partial) return;
      this.profile = {
        ...(this.profile || {}),
        ...partial
      };
      persist({ token: this.token, role: this.role, profile: this.profile });
    }
  }
});
