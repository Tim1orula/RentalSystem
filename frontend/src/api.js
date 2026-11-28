// API client. Endpoints and response quirks match the Spring Boot backend.
export const TOKEN_KEY = 'rentflow.token';

let onUnauthorized = null;
export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler;
}

function extractMessage(data, response) {
  if (data && typeof data === 'object') {
    // Validation errors come back as an array of "field:message" strings.
    if (Array.isArray(data.message)) return data.message.join('; ');
    if (typeof data.message === 'string' && data.message) return data.message;
    if (typeof data.error === 'string' && data.error) return data.error;
  }
  if (typeof data === 'string' && data) return data;
  return `Request failed (${response.status})`;
}

export async function request(method, path, body, { auth = true } = {}) {
  const headers = {};
  if (body !== undefined) headers['Content-Type'] = 'application/json';

  const token = localStorage.getItem(TOKEN_KEY);
  if (auth && token) headers.Authorization = 'Bearer ' + token;

  const response = await fetch(path, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined
  });

  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = text;
    }
  }

  if (!response.ok) {
    const error = new Error(extractMessage(data, response));
    error.status = response.status;
    if (auth && response.status === 401 && onUnauthorized) onUnauthorized();
    throw error;
  }
  return data;
}

export const Api = {
  // Properties: the backend returns keys with spaces.
  properties: async () => (await request('GET', '/api/property')).map(p => ({
    id: p['Property Id'],
    name: p['Property name'],
    address: p['Address'],
    description: p['Description'] || '',
    owner: p['Owner'] || '',
    hasImage: !!p['Has Image']
  })),
  createProperty: body => request('POST', '/api/property/create', body),
  // The backend only allows the name to change, and as a query parameter.
  updateProperty: (id, name) => request('PUT', `/api/property/${id}?name=${encodeURIComponent(name)}`),

  units: propertyId => request('GET', `/api/units/property/${propertyId}`),
  createUnit: body => request('POST', '/api/units', body),
  updateUnit: (id, body) => request('PUT', `/api/units/${id}`, body),

  tenants: () => request('GET', '/api/tenants'),
  createTenant: body => request('POST', '/api/tenants', body),
  updateTenant: (id, body) => request('PUT', `/api/tenants/${id}`, body),
  tenantNotifications: tenantId => request('GET', `/api/tenants/${tenantId}/notifications`),

  leases: () => request('GET', '/api/leases'),
  createLease: body => request('POST', '/api/leases', body),

  paymentsForProperty: propertyId => request('GET', `/api/payments/property/${propertyId}`),
  createPayment: body => request('POST', '/api/payments', body),

  chargesForLease: leaseId => request('GET', `/api/rent-charges/lease/${leaseId}`),
  createCharge: body => request('POST', '/api/rent-charges', body),

  maintenance: () => request('GET', '/api/maintenance'),
  updateMaintenance: (id, body) => request('PATCH', `/api/maintenance/${id}/status`, body),

  pendingPaymentClaims: () => request('GET', '/api/payment-claims/pending'),
  confirmPaymentClaim: id => request('POST', `/api/payment-claims/${id}/confirm`),
  rejectPaymentClaim: id => request('POST', `/api/payment-claims/${id}/reject`),

  createLandlord: businessName => request('POST', `/api/landlords?businessName=${encodeURIComponent(businessName)}`),

  login: (username, password) => request('POST', '/auth/login', { username, password }, { auth: false }),
  register: body => request('POST', '/auth/register', body, { auth: false }),

  // Tenant portal. These endpoints do not exist on the backend yet.
  tenantLogin: (identifier, password) => request('POST', '/auth/tenant/login', { identifier, password }, { auth: false }),
  tenantRegister: body => request('POST', '/auth/tenant/register', body, { auth: false }),
  tenantMe: () => request('GET', '/api/tenant/me'),
  tenantPayments: () => request('GET', '/api/tenant/payments'),
  retryNotification: (tenantId, id) => request('POST', `/api/tenants/${tenantId}/notifications/${id}/retry`),
  forgotPassword: (accountType, identifier) =>
    request('POST', '/auth/password/forgot', { accountType, identifier }, { auth: false }),
  resetPassword: (token, password) =>
    request('POST', '/auth/password/reset', { token, password }, { auth: false }),

  tenantMaintenance: () => request('GET', '/api/tenant/maintenance'),
  tenantReportProblem: body => request('POST', '/api/tenant/maintenance', body),
  tenantPaymentClaim: body => request('POST', '/api/tenant/payment-claims', body)
};

// Uploads a photo for one of the landlord's properties. Sent as multipart, not JSON.
export async function uploadPropertyImage(propertyId, file) {
  const token = localStorage.getItem(TOKEN_KEY);
  const form = new FormData();
  form.append('file', file);
  const response = await fetch(`/api/property/${propertyId}/image`, {
    method: 'POST',
    headers: token ? { Authorization: 'Bearer ' + token } : {},
    body: form
  });
  if (!response.ok) {
    let message = `Upload failed (${response.status})`;
    try {
      const data = await response.json();
      if (data && data.message) message = data.message;
    } catch {
      // Not JSON; keep the generic message.
    }
    throw new Error(message);
  }
}

// Returns a temporary URL for the photo, or null when the property has none.
export async function fetchPropertyImage(propertyId) {
  const token = localStorage.getItem(TOKEN_KEY);
  const response = await fetch(`/api/property/${propertyId}/image`, {
    headers: token ? { Authorization: 'Bearer ' + token } : {}
  });
  if (response.status === 404) return null;
  if (!response.ok) throw new Error('Could not load the photo');
  return URL.createObjectURL(await response.blob());
}

// Removes the property's photo.
export async function removePropertyImage(propertyId) {
  const token = localStorage.getItem(TOKEN_KEY);
  const response = await fetch(`/api/property/${propertyId}/image`, {
    method: 'DELETE',
    headers: token ? { Authorization: 'Bearer ' + token } : {}
  });
  if (!response.ok) throw new Error(`Could not remove the photo (${response.status})`);
}
