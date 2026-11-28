// Lookups and derived values over the loaded data. Pure functions, no React.
import { num, same, monthOf, sum } from './format.js';

export const propertyById = (data, id) => data.properties.find(p => same(p.id, id));
export const unitById = (data, id) => data.units.find(u => same(u.id, id));
export const tenantById = (data, id) => data.tenants.find(t => same(t.id, id));
export const leaseById = (data, id) => data.leases.find(l => same(l.id, id));
export const maintenanceById = (data, id) => data.maintenance.find(m => same(m.id, id));

export const propertyName = (data, id) => propertyById(data, id)?.name ?? '—';
export const unitsOfProperty = (data, propertyId) => data.units.filter(u => same(u.propertyId, propertyId));
export const allPayments = data => Object.values(data.paymentsByProperty).flat();
export const leaseLabel = lease => `${lease.tenantName} · ${lease.unitNumber}`;
export const isOpenCharge = charge => charge.status === 'UNPAID' || charge.status === 'PARTIALLY_PAID';
export const activeLeaseForTenant = (data, tenantId) =>
  data.leases.find(l => same(l.tenantId, tenantId) && l.status === 'ACTIVE');

// Leases whose unit belongs to the given property.
export function leasesOfProperty(data, propertyId) {
  const unitIds = unitsOfProperty(data, propertyId).map(u => u.id);
  return data.leases.filter(l => unitIds.some(id => same(id, l.unitId)));
}

// Sum of payments received in a month, for an optional list of payments.
export const receivedInMonth = (payments, month) =>
  sum(payments.filter(p => monthOf(p.paymentDate) === month).map(p => num(p.amount)));

// Rent charges falling due in a month (voided charges excluded).
export const rentDueInMonth = (charges, month) =>
  charges.filter(c => c.chargeType === 'RENT' && c.status !== 'VOID' && monthOf(c.dueDate) === month);

import { PAYMENT_METHODS } from './constants.js';
import { label as humanLabel } from './format.js';
export const methodLabel = value => PAYMENT_METHODS.find(m => m.value === value)?.label ?? humanLabel(value);
