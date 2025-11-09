import http from './httpClient';
import { unwrap } from './apiResult';

export function registerOwner(payload) {
  return http.post('/v1/owner-auth/register', payload).then(unwrap);
}

export function loginOwner(payload) {
  return http.post('/v1/owner-auth/login', payload).then(unwrap);
}

export function fetchOwnerProfile() {
  return http.get('/v1/owner-auth/me').then(unwrap);
}

export function updateOwnerProfile(payload) {
  return http.put('/v1/owner-auth/me', payload).then(unwrap);
}

export function logoutOwner() {
  return http.post('/v1/owner-auth/logout').then(unwrap);
}
