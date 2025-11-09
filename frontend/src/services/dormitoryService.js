import http from './httpClient';
import { unwrap, withPagination } from './apiResult';

export function fetchDormitories(params = {}) {
  const { page = 1, size = 20, keyword = '' } = params;
  const query = new URLSearchParams({
    page,
    size,
    ...(keyword ? { q: keyword } : {})
  });
  return http.get(`/v1/dormitories?${query.toString()}`).then(withPagination);
}

export function fetchDormitoryDetail(id) {
  return http.get(`/v1/dormitories/${id}`).then(unwrap);
}

export function fetchDormitoryHierarchy(options = {}) {
  const { includeLocked = false } = options;
  const query = new URLSearchParams({
    includeLocked
  });
  return http.get(`/v1/dormitories/hierarchy?${query.toString()}`).then(unwrap);
}

export function createDormitory(payload) {
  return http.post('/v1/dormitories', payload).then(unwrap);
}

export function updateDormitory(id, payload) {
  return http.put(`/v1/dormitories/${id}`, payload).then(unwrap);
}

export function deleteDormitory(id) {
  return http.delete(`/v1/dormitories/${id}`).then(unwrap);
}

export function fetchCampuses(options = {}) {
  const { includeLocked = true } = options;
  const query = new URLSearchParams({ includeLocked });
  return http.get(`/v1/dormitories/campuses?${query.toString()}`).then(unwrap);
}

export function createCampus(payload) {
  return http.post('/v1/dormitories/campuses', payload).then(unwrap);
}

export function updateCampus(id, payload) {
  return http.put(`/v1/dormitories/campuses/${id}`, payload).then(unwrap);
}

export function deleteCampus(id) {
  return http.delete(`/v1/dormitories/campuses/${id}`).then(unwrap);
}

export function fetchSections(params = {}) {
  const { campusId, includeLocked = true } = params;
  const query = new URLSearchParams({ campusId, includeLocked });
  return http.get(`/v1/dormitories/sections?${query.toString()}`).then(unwrap);
}

export function createSection(payload) {
  return http.post('/v1/dormitories/sections', payload).then(unwrap);
}

export function updateSection(id, payload) {
  return http.put(`/v1/dormitories/sections/${id}`, payload).then(unwrap);
}

export function deleteSection(id) {
  return http.delete(`/v1/dormitories/sections/${id}`).then(unwrap);
}

export function fetchBuildings(params = {}) {
  const { sectionId, includeLocked = true } = params;
  const query = new URLSearchParams({ sectionId, includeLocked });
  return http.get(`/v1/dormitories/buildings?${query.toString()}`).then(unwrap);
}

export function createBuilding(payload) {
  return http.post('/v1/dormitories/buildings', payload).then(unwrap);
}

export function updateBuilding(id, payload) {
  return http.put(`/v1/dormitories/buildings/${id}`, payload).then(unwrap);
}

export function deleteBuilding(id) {
  return http.delete(`/v1/dormitories/buildings/${id}`).then(unwrap);
}
