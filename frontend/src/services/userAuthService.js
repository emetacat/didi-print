import http from './httpClient';
import { unwrap } from './apiResult';

export function registerUser(payload) {
  return http.post('/v1/user-auth/register', payload).then(unwrap);
}

export function loginUser(payload) {
  return http.post('/v1/user-auth/login', payload).then(unwrap);
}

export function fetchUserProfile() {
  return http.get('/v1/user-auth/me').then(unwrap);
}

export function logoutUser() {
  return http.post('/v1/user-auth/logout').then(unwrap);
}
