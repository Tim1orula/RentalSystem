// Formatting and date helpers. Dates from the backend are "2026-10-29" or "2026-10-29T15:01:00".

export const num = value => Number(value || 0);
export const sum = list => list.reduce((total, n) => total + n, 0);
export const same = (a, b) => String(a) === String(b);

export function money(amount) {
  return 'KSh ' + num(amount).toLocaleString('en-KE');
}

export function toISODate(date) {
  const local = new Date(date.getTime() - date.getTimezoneOffset() * 60000);
  return local.toISOString().slice(0, 10);
}

export const todayISO = () => toISODate(new Date());

export function monthOf(value) {
  return String(value || '').slice(0, 7);
}

export function monthKeyFor(monthsBack) {
  const d = new Date();
  d.setDate(1);
  d.setMonth(d.getMonth() - monthsBack);
  return toISODate(d).slice(0, 7);
}

export function monthKeysBack(count) {
  return Array.from({ length: count }, (_, i) => monthKeyFor(count - 1 - i));
}

export function monthLabel(key) {
  const [year, month] = key.split('-').map(Number);
  return new Date(year, month - 1, 1).toLocaleDateString('en-GB', { month: 'short' });
}

export function lastDayOf(key) {
  const [year, month] = key.split('-').map(Number);
  return toISODate(new Date(year, month, 0));
}

export function fmtDate(value) {
  if (!value) return '—';
  return new Date(String(value).slice(0, 10) + 'T00:00:00').toLocaleDateString('en-GB', {
    day: '2-digit', month: 'short', year: 'numeric'
  });
}

export function fmtDateTime(value) {
  if (!value) return '—';
  return new Date(value).toLocaleString('en-GB', {
    day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit'
  });
}

// "PENDING_PAYMENT" -> "Pending payment"
export function label(value) {
  const text = String(value || '').replace(/_/g, ' ').toLowerCase();
  return text.charAt(0).toUpperCase() + text.slice(1);
}

// The username is the "sub" claim of the JWT.
export function usernameFromToken(token) {
  try {
    const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(payload)).sub || '';
  } catch {
    return '';
  }
}

// The role is read from the JWT "role" claim. Accounts without one are treated as landlords.
export function roleFromToken(token) {
  try {
    const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(payload)).role || 'LANDLORD';
  } catch {
    return 'LANDLORD';
  }
}
