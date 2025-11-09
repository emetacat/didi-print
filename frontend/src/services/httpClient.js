import axios from 'axios';
import { useSessionStore } from '@/stores/sessionStore';

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api';

const http = axios.create({
  baseURL,
  timeout: 15000
});

http.interceptors.request.use((config) => {
  const session = useSessionStore();
  if (session.isAuthenticated) {
    config.headers.Authorization = `Bearer ${session.token}`;
  }
  return config;
});

http.interceptors.response.use(
  (response) => response.data,
  (error) => {
    const session = useSessionStore();
    if (error?.response?.status === 401) {
      session.clear();
    }
    return Promise.reject(error);
  }
);

export default http;
