export const PAGE_TITLES = {
  dashboard: 'Dashboard',
  properties: 'Properties',
  units: 'Units',
  tenants: 'Tenants',
  leases: 'Leases',
  payments: 'Payments',
  charges: 'Rent charges',
  maintenance: 'Maintenance',
  reports: 'Reports'
};

export const NEW_TENANT = '__new__';
export const UNIT_TYPE_SUGGESTIONS = ['Bedsitter', '1 Bedroom', '2 Bedroom', '3 Bedroom', 'Shop'];

export const PAYMENT_METHODS = [
  { value: 'MPESA', label: 'M-Pesa' },
  { value: 'BANK', label: 'Bank' },
  { value: 'CASH', label: 'Cash' },
  { value: 'OTHER', label: 'Other' }
];

export const CHARGE_TYPES = [
  { value: 'RENT', label: 'Rent' },
  { value: 'UTILITY', label: 'Utility (water, electricity)' },
  { value: 'OTHER', label: 'Other' }
];

export const RENT_FREQUENCIES = [
  { value: 'MONTHLY', label: 'Monthly' },
  { value: 'QUARTERLY', label: 'Quarterly' },
  { value: 'YEARLY', label: 'Yearly' }
];

export const MAINTENANCE_STATUSES = [
  { value: 'OPEN', label: 'Open' },
  { value: 'IN_PROGRESS', label: 'In progress' },
  { value: 'RESOLVED', label: 'Resolved' },
  { value: 'CANCELLED', label: 'Cancelled' }
];

// Which colour a status gets: ok (green), warn (amber), bad (red), anything else neutral.
export const STATUS_TONE = {
  ACTIVE: 'ok', OCCUPIED: 'ok', RESOLVED: 'ok', PAID: 'ok', SENT: 'ok', DELIVERED: 'ok',
  PENDING_PAYMENT: 'warn', IN_PROGRESS: 'warn', PARTIALLY_PAID: 'warn', MAINTENANCE: 'warn',
  PENDING: 'warn', SENDING: 'warn',
  UNPAID: 'bad', OPEN: 'bad', TERMINATED: 'bad', EXPIRED: 'bad', FAILED: 'bad'
};

// Plain-language explanations for the error codes stored on notifications.
export const NOTIFICATION_ERRORS = {
  PROVIDER_FORBIDDEN: 'The provider refused this message. Check the sender is verified and the recipient is allowed on the account.',
  PROVIDER_AUTH_FAILED: 'The provider rejected the API key. Check the credentials in the server configuration. Will retry.',
  PROVIDER_NOT_FOUND: 'The provider endpoint was not found. Check the base URL in the server configuration.',
  INVALID_RECIPIENT: 'The phone number or email address is not valid. Correct the tenant record.',
  INVALID_REQUEST: 'The provider rejected the request. Check the sender and message content.',
  RATE_LIMITED: 'Too many requests to the provider. Will retry.',
  PROVIDER_TIMEOUT: 'The provider did not answer in time. Will retry.',
  PROVIDER_UNAVAILABLE: 'The provider is having problems on its side. Will retry.',
  NETWORK_ERROR: 'The server could not reach the provider. Will retry.',
  UNKNOWN: 'The provider failed in an unexpected way. Will retry.',
  CIRCUIT_OPEN: 'Sending on this channel is paused after repeated failures. It resumes on its own.',
  CHANNEL_NOT_CONFIGURED: 'This channel is switched off in the server configuration.',
  RETRIES_EXHAUSTED: 'Gave up after all retry attempts.'
};
