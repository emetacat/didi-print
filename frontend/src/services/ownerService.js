import http from './httpClient';
import { unwrap, withPagination } from './apiResult';

export function fetchOwners(params = {}) {
  const { page = 1, size = 10, keyword = '', status } = params;
  const query = new URLSearchParams({
    page,
    size
  });
  if (keyword) {
    query.set('q', keyword);
  }
  if (status) {
    query.set('status', status);
  }
  return http.get(`/v1/owners?${query.toString()}`).then(withPagination);
}

export function fetchOwnerDetail(id) {
  return http.get(`/v1/owners/${id}`).then(unwrap);
}

export function createOwner(payload) {
  return http.post('/v1/owners', payload).then(unwrap);
}

export function updateOwner(id, payload) {
  return http.put(`/v1/owners/${id}`, payload).then(unwrap);
}

export function deleteOwner(id) {
  return http.delete(`/v1/owners/${id}`).then(unwrap);
}
