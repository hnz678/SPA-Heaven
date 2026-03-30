function buildHeaders(token, mode = 'json') {
  const headers = {};
  if (mode === 'json') headers['Content-Type'] = 'application/json';
  if (token) headers.Authorization = `Bearer ${token}`;
  return headers;
}

async function request(url, options = {}) {
  const response = await fetch(url, options);
  const text = await response.text();
  const isJson = (response.headers.get('content-type') || '').includes('application/json');
  const data = text ? (isJson ? JSON.parse(text) : text) : null;
  if (!response.ok) {
    throw new Error(data?.message || data?.error || 'Request failed');
  }
  return data;
}

export const api = {
  login: (payload) => request('/api/auth/login', { method: 'POST', headers: buildHeaders(), body: JSON.stringify(payload) }),
  register: (payload) => request('/api/auth/register', { method: 'POST', headers: buildHeaders(), body: JSON.stringify(payload) }),
  reservations: (token) => request('/api/reservations', { headers: buildHeaders(token, 'none') }),
  createReservation: (token, payload) => request('/api/reservations', { method: 'POST', headers: buildHeaders(token), body: JSON.stringify(payload) }),
  updateReservation: (token, id, payload) => request(`/api/reservations/${id}`, { method: 'PUT', headers: buildHeaders(token), body: JSON.stringify(payload) }),
  cancelReservation: (token, id) => request(`/api/reservations/${id}`, { method: 'DELETE', headers: buildHeaders(token, 'none') }),
  availability: (token, query) => request(`/api/availability?date=${query.date}&serviceId=${query.serviceId}&preferredGender=${query.preferredGender || ''}`, { headers: buildHeaders(token, 'none') }),
  pay: (token, payload) => request('/api/payments', { method: 'POST', headers: buildHeaders(token), body: JSON.stringify(payload) }),
  reassignments: (token) => request('/api/requests/reassignments', { headers: buildHeaders(token, 'none') }),
  createReassignment: (token, payload) => request('/api/requests/reassignments', { method: 'POST', headers: buildHeaders(token), body: JSON.stringify(payload) }),
  blockRequests: (token) => request('/api/requests/block-times', { headers: buildHeaders(token, 'none') }),
  createBlock: (token, payload) => request('/api/requests/block-times', { method: 'POST', headers: buildHeaders(token), body: JSON.stringify(payload) }),
  reviewReassignment: (token, id, payload) => request(`/api/manager/reassignments/${id}/review`, { method: 'POST', headers: buildHeaders(token), body: JSON.stringify(payload) }),
  reviewBlock: (token, id, payload) => request(`/api/manager/block-times/${id}/review`, { method: 'POST', headers: buildHeaders(token), body: JSON.stringify(payload) }),
  therapistSchedule: (token) => request('/api/therapist/schedule', { headers: buildHeaders(token, 'none') }),
  clientProfile: (token) => request('/api/client/profile', { headers: buildHeaders(token, 'none') }),
  updateClientProfile: (token, payload) => {
    const formData = new FormData();
    Object.entries(payload).forEach(([key, value]) => {
      if (value === undefined || value === null || value === '') return;
      if (key === 'photoFile') {
        if (value) formData.append('photoFile', value);
        return;
      }
      formData.append(key, value);
    });
    return request('/api/client/profile', {
      method: 'PUT',
      headers: buildHeaders(token, 'none'),
      body: formData,
    });
  },
};
