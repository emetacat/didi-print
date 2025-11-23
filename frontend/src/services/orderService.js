import http from './httpClient';
import { unwrap } from './apiResult';

export function fetchOrderById(id) {
  if (!id) {
    return Promise.reject(new Error('Missing order ID'));
  }
  return http.get(`/v1/orders/${id}`).then(unwrap);
}

export function submitOrder(payload, files) {
  const uploadFiles = Array.isArray(files) ? files : files ? [files] : [];
  if (!payload || !uploadFiles.length) {
    return Promise.reject(new Error('Order payload and at least 1 file are required'));
  }
  const formData = new FormData();
  formData.append(
    'payload',
    new Blob([JSON.stringify(payload)], { type: 'application/json' })
  );
  uploadFiles.forEach((file, index) => {
    const field = index === 0 ? 'file' : 'extraFiles';
    formData.append(field, file);
  });
  return http
    .post('/v1/orders', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    .then(unwrap);
}

export function acceptOrder(id, note = '') {
  if (!id) {
    return Promise.reject(new Error('Missing order ID'));
  }
  return http.post(`/v1/orders/${id}/accept`, { note }).then(unwrap);
}

export function buildOrderFileUrl(id) {
  return `${http.defaults.baseURL}/v1/orders/${id}/file`;
}
