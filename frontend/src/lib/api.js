const BASE = (process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080') + '/api';
const TOKEN_KEY = 'restaurante.token';

export const token = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (value) => localStorage.setItem(TOKEN_KEY, value),
  clear: () => localStorage.removeItem(TOKEN_KEY),
};

let onUnauthorized = () => {};
export const setUnauthorizedHandler = (handler) => { onUnauthorized = handler; };

async function request(method, path, body, { anonymous = false } = {}) {
  const headers = {};
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  // Public calls go without a token: an expired one would get them rejected
  if (!anonymous && token.get()) headers.Authorization = `Bearer ${token.get()}`;

  let response;
  try {
    response = await fetch(BASE + path, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new Error('Cannot reach the server. Is the backend running?');
  }

  const text = await response.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch { /* non-JSON body */ }

  if (!response.ok) {
    if (response.status === 401 && headers.Authorization) onUnauthorized();
    throw new Error(data?.detail || `Request failed (${response.status})`);
  }
  return data;
}

const open = { anonymous: true };

export const api = {
  login: (body) => request('POST', '/auth/login', body, open),
  register: (body) => request('POST', '/auth/register', body, open),
  me: () => request('GET', '/users/me'),

  users: () => request('GET', '/users'),
  createUser: (body) => request('POST', '/users', body),

  menu: () => request('GET', '/menu-items', undefined, open),
  createItem: (body) => request('POST', '/menu-items', body),
  updateItem: (id, body) => request('PUT', `/menu-items/${id}`, body),
  setAvailability: (id, available) => request('PATCH', `/menu-items/${id}/availability?available=${available}`),
  deleteItem: (id) => request('DELETE', `/menu-items/${id}`),

  placeOrder: (body) => request('POST', '/orders', body),
  allOrders: () => request('GET', '/orders'),
  myOrders: () => request('GET', '/orders/my-orders'),
  setOrderStatus: (id, status) => request('PATCH', `/orders/${id}/status?status=${status}`),

  pay: (body) => request('POST', '/payments', body),
  allPayments: () => request('GET', '/payments'),
  myPayments: () => request('GET', '/payments/my-payments'),
  setPaymentStatus: (id, status) => request('PATCH', `/payments/${id}/status?status=${status}`),
};
