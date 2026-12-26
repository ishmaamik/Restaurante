export const money = (value) => `$${Number(value).toFixed(2)}`;

export const when = (iso) =>
  new Date(iso).toLocaleString(undefined, { day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' });

export const ORDER_STATUSES = ['PLACED', 'CONFIRMED', 'PREPARING', 'READY', 'SERVED'];

export const label = (value) =>
  value.charAt(0) + value.slice(1).toLowerCase().replace('_', ' ');

export const homeFor = (role) =>
  ({ COOK: '/kitchen', MANAGER: '/manage/menu' })[role] || '/';
