import http from './httpClient';
import { unwrap, withPagination } from './apiResult';

export function fetchPrinters(params = {}) {
  const { page = 1, size = 10, keyword = '' } = params;
  const query = new URLSearchParams({
    page,
    size,
    ...(keyword ? { q: keyword } : {})
  });
  return http
    .get(`/v1/printers?${query.toString()}`)
    .then(withPagination);
}

export function fetchPrinterDetail(id) {
  return http.get(`/v1/printers/${id}`).then(unwrap);
}

export function createPrinter(payload) {
  return http.post('/v1/printers', payload).then(unwrap);
}

export function updatePrinter(id, payload) {
  return http.put(`/v1/printers/${id}`, payload).then(unwrap);
}

export function deletePrinter(id) {
  return http.delete(`/v1/printers/${id}`).then(unwrap);
}
