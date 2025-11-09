export function unwrap(response) {
  if (!response) {
    throw new Error('未收到服务端响应');
  }
  const { code, data, msg } = response;
  if (code && Number(code) !== 200) {
    throw new Error(msg || '请求失败');
  }
  return data ?? null;
}

export function withPagination(response) {
  const data = unwrap(response);
  if (!data) {
    return {
      records: [],
      total: 0,
      current: 1,
      size: 10
    };
  }
  return {
    records: data.records ?? [],
    total: data.total ?? 0,
    current: data.current ?? 1,
    size: data.size ?? 10
  };
}
