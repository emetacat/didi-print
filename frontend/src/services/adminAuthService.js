import http from './httpClient';
import { unwrap } from './apiResult';

export function loginAdmin(payload) {
  return http.post('/v1/admin-auth/login', payload).then(unwrap);
}

export function fetchAdminProfile() {
  return http.get('/v1/admin-auth/me').then(unwrap);
}

export function logoutAdmin() {
  return http.post('/v1/admin-auth/logout').then(unwrap);
}

