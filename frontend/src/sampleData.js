// Sample data for previewing the app with "npm run dev". It is never used in the production build.
import { monthKeyFor } from './format.js';

// Day of a month, counted back from the current month (0 = this month).
const day = (monthsBack, d) => `${monthKeyFor(monthsBack)}-${String(d).padStart(2, '0')}`;
const monthStart = monthsBack => day(monthsBack, 1);

const properties = [
  { id: 1, name: 'Green View Apartments', address: 'Ngong Road, Nairobi', description: '', owner: '' },
  { id: 2, name: 'Sunrise Residency', address: 'Kileleshwa, Nairobi', description: '', owner: '' },
  { id: 3, name: 'Trinity Gardens', address: 'Kilimani, Nairobi', description: '', owner: '' }
];

const units = [
  { id: 1, propertyId: 1, unitNumber: 'A1', unitType: '1 Bedroom', defaultRentAmount: 25000, status: 'OCCUPIED', description: '' },
  { id: 2, propertyId: 1, unitNumber: 'A2', unitType: '2 Bedroom', defaultRentAmount: 35000, status: 'OCCUPIED', description: '' },
  { id: 3, propertyId: 1, unitNumber: 'A3', unitType: 'Bedsitter', defaultRentAmount: 15000, status: 'AVAILABLE', description: '' },
  { id: 4, propertyId: 2, unitNumber: 'B1', unitType: '2 Bedroom', defaultRentAmount: 30000, status: 'OCCUPIED', description: '' },
  { id: 5, propertyId: 2, unitNumber: 'B2', unitType: '1 Bedroom', defaultRentAmount: 22000, status: 'MAINTENANCE', description: '' },
  { id: 6, propertyId: 2, unitNumber: 'B3', unitType: '2 Bedroom', defaultRentAmount: 30000, status: 'OCCUPIED', description: '' },
  { id: 7, propertyId: 3, unitNumber: 'C1', unitType: '3 Bedroom', defaultRentAmount: 45000, status: 'OCCUPIED', description: '' },
  { id: 8, propertyId: 3, unitNumber: 'C2', unitType: '1 Bedroom', defaultRentAmount: 25000, status: 'AVAILABLE', description: '' }
];

const tenants = [
  { id: 1, name: 'Mary Wanjiku', phone: '0712 345 678', email: 'mary@example.com', status: 'ACTIVE' },
  { id: 2, name: 'Peter Otieno', phone: '0722 111 222', email: 'peter@example.com', status: 'ACTIVE' },
  { id: 3, name: 'Grace Achieng', phone: '0733 555 444', email: 'grace@example.com', status: 'ACTIVE' },
  { id: 4, name: 'John Kamau', phone: '0744 987 654', email: 'john@example.com', status: 'ACTIVE' }
];

const leases = [
  { id: 1, tenantId: 1, tenantName: 'Mary Wanjiku', unitId: 1, unitNumber: 'A1', startDate: monthStart(12), endDate: null, rentAmount: 25000, rentFrequency: 'MONTHLY', status: 'ACTIVE' },
  { id: 2, tenantId: 2, tenantName: 'Peter Otieno', unitId: 2, unitNumber: 'A2', startDate: monthStart(8), endDate: null, rentAmount: 35000, rentFrequency: 'MONTHLY', status: 'ACTIVE' },
  { id: 3, tenantId: 3, tenantName: 'Grace Achieng', unitId: 4, unitNumber: 'B1', startDate: monthStart(6), endDate: null, rentAmount: 30000, rentFrequency: 'MONTHLY', status: 'ACTIVE' },
  { id: 4, tenantId: 4, tenantName: 'John Kamau', unitId: 7, unitNumber: 'C1', startDate: monthStart(10), endDate: null, rentAmount: 45000, rentFrequency: 'MONTHLY', status: 'ACTIVE' }
];

const rent = (leaseId, monthsBack, amount, status) => ({
  id: `r${leaseId}-${monthsBack}`,
  leaseId,
  chargeType: 'RENT',
  status,
  dueDate: monthStart(monthsBack),
  periodStart: monthStart(monthsBack),
  periodEnd: day(monthsBack, 28),
  amount,
  description: ''
});

const charges = [
  rent(1, 0, 25000, 'PAID'), rent(1, 1, 25000, 'PAID'),
  rent(2, 0, 35000, 'PAID'), rent(2, 1, 35000, 'PAID'),
  rent(3, 0, 30000, 'UNPAID'), rent(3, 1, 30000, 'PAID'),
  rent(4, 0, 45000, 'PARTIALLY_PAID'), rent(4, 1, 45000, 'PAID'),
  { id: 'u2', leaseId: 2, chargeType: 'UTILITY', status: 'UNPAID', dueDate: day(0, 15), periodStart: monthStart(0), periodEnd: day(0, 28), amount: 1800, description: 'Water – this month' }
];

const payment = (tenantName, paymentDate, amount, reference) => ({
  tenantName, paymentDate, amount, paymentMethod: 'MPESA', reference, notes: null
});

const paymentsByProperty = {
  1: [
    payment('Mary Wanjiku', day(0, 2), 25000, 'QWE1RTY2UI'),
    payment('Mary Wanjiku', day(1, 2), 25000, 'QWE1RTY2UJ'),
    payment('Peter Otieno', day(0, 3), 35000, 'ABC9XYZ123'),
    payment('Peter Otieno', day(1, 3), 35000, 'ABC9XYZ124')
  ],
  2: [
    payment('Grace Achieng', day(1, 4), 30000, 'LMN4OPQ567')
  ],
  3: [
    payment('John Kamau', day(0, 5), 20000, 'RST8UVW901'),
    payment('John Kamau', day(1, 5), 45000, 'RST8UVW902')
  ]
};

const maintenance = [
  { id: 1, title: 'Leaking kitchen tap', description: 'Water dripping constantly', unitNumber: 'A2', propertyName: 'Green View Apartments', tenantName: 'Peter Otieno', status: 'OPEN', cost: null, reportedAt: day(0, 10) },
  { id: 2, title: 'Broken gate lock', description: 'Lock no longer closes', unitNumber: 'B2', propertyName: 'Sunrise Residency', tenantName: null, status: 'IN_PROGRESS', cost: 3500, reportedAt: day(0, 12) },
  { id: 3, title: 'Painting touch-up', description: 'Hallway walls', unitNumber: 'A1', propertyName: 'Green View Apartments', tenantName: 'Mary Wanjiku', status: 'RESOLVED', cost: 8000, reportedAt: day(1, 20) }
];

// Sample tenant account for the tenant preview.
export const SAMPLE_TENANT = {
  me: {
    name: 'Mary Wanjiku',
    property: 'Green View Apartments',
    unit: 'A1',
    leaseEnds: null,
    outstanding: 0,
    paybill: '123456',
    accountNumber: '0712345678'
  },
  payments: [
    { paymentDate: day(0, 2), amount: 25000, paymentMethod: 'MPESA', reference: 'QWE1RTY2UI' },
    { paymentDate: day(1, 2), amount: 25000, paymentMethod: 'MPESA', reference: 'QWE1RTY2UJ' }
  ]
};

export const SAMPLE_DATA = {
  properties,
  units,
  tenants,
  leases,
  paymentsByProperty,
  charges,
  maintenance
};
