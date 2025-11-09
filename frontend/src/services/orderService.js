import http from './httpClient';
import { unwrap } from './apiResult';

export function fetchOrderById(id) {
  if (!id) {
    return Promise.reject(new Error('缺少订单ID'));
  }
  return http.get(`/v1/orders/${id}`).then(unwrap);
}

export function submitOrder(payload, file) {
  if (!payload || !file) {
    return Promise.reject(new Error('请完善订单信息和上传文件'));
  }
  const formData = new FormData();
  formData.append(
    'payload',
    new Blob([JSON.stringify(payload)], { type: 'application/json' })
  );
  formData.append('file', file);
  return http.post('/v1/orders', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  }).then(unwrap);
}

export function acceptOrder(id, note = '') {
  if (!id) {
    return Promise.reject(new Error('缺少订单ID'));
  }
  return http.post(`/v1/orders/${id}/accept`, { note }).then(unwrap);
}

export function buildOrderFileUrl(id) {
  return `${http.defaults.baseURL}/v1/orders/${id}/file`;
}
