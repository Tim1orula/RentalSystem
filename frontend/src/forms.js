// Form definitions for every record. Each one maps the form values to the request body
// the backend expects, and runs the same checks the original app ran before saving.
import { Api } from './api.js';
import {
  NEW_TENANT, UNIT_TYPE_SUGGESTIONS, PAYMENT_METHODS, CHARGE_TYPES, RENT_FREQUENCIES, MAINTENANCE_STATUSES
} from './constants.js';
import { todayISO, monthKeyFor, lastDayOf, label } from './format.js';
import { propertyName, leaseLabel, unitsOfProperty } from './logic.js';

export function propertyRenameForm(property) {
  return {
    title: 'Rename property',
    submitLabel: 'Save',
    fields: [{ name: 'name', label: 'Property name', required: true, wide: true }],
    values: { name: property.name },
    onSubmit: raw => Api.updateProperty(property.id, raw.name.trim()),
    success: 'Property renamed.'
  };
}

export function propertyForm() {
  return {
    title: 'Add property',
    submitLabel: 'Create property',
    fields: [
      { name: 'propertyName', label: 'Property name', required: true },
      { name: 'address', label: 'Address', required: true, wide: true },
      { name: 'description', label: 'Description', type: 'textarea', wide: true }
    ],
    onSubmit: raw => Api.createProperty({
      propertyName: raw.propertyName.trim(),
      address: raw.address.trim(),
      description: raw.description.trim() || null
    }),
    success: 'Property created.'
  };
}

function unitBody(raw) {
  return {
    propertyId: Number(raw.propertyId),
    unitNumber: raw.unitNumber.trim(),
    unitType: raw.unitType.trim() || null,
    defaultRentAmount: Number(raw.defaultRentAmount),
    description: raw.description.trim() || null
  };
}

export function unitForm(data, unit = null) {
  const fields = [
    {
      name: 'propertyId', label: 'Property', type: 'select', required: true, wide: true,
      options: data.properties.map(p => ({ value: p.id, label: p.name }))
    },
    { name: 'unitNumber', label: 'Unit number', required: true },
    { name: 'unitType', label: 'Unit type', suggestions: UNIT_TYPE_SUGGESTIONS },
    { name: 'defaultRentAmount', label: 'Default rent (KSh)', type: 'number', required: true },
    { name: 'description', label: 'Description', type: 'textarea', wide: true }
  ];
  if (unit) {
    return {
      title: 'Edit unit',
      submitLabel: 'Save',
      fields,
      values: { ...unit, propertyId: unit.propertyId, unitType: unit.unitType || '', description: unit.description || '' },
      onSubmit: raw => Api.updateUnit(unit.id, unitBody(raw)),
      success: 'Unit updated.'
    };
  }
  return {
    title: 'Add unit',
    submitLabel: 'Create unit',
    fields,
    onSubmit: raw => Api.createUnit(unitBody(raw)),
    success: 'Unit created.'
  };
}

function tenantBody(raw) {
  return {
    firstName: raw.firstName.trim(),
    lastName: raw.lastName.trim(),
    phone: raw.phone.trim(),
    email: raw.email.trim() || null,
    nationalId: raw.nationalId.trim()
  };
}

const tenantFields = [
  { name: 'firstName', label: 'First name', required: true },
  { name: 'lastName', label: 'Last name', required: true },
  { name: 'phone', label: 'Phone', required: true },
  { name: 'email', label: 'Email', type: 'email' },
  { name: 'nationalId', label: 'National ID', required: true, wide: true }
];

export function tenantForm(tenant = null) {
  if (tenant) {
    // The backend returns the full name only, so split it for editing.
    const [firstName, ...rest] = tenant.name.split(' ');
    return {
      title: 'Edit tenant',
      submitLabel: 'Save',
      fields: tenantFields,
      values: { firstName, lastName: rest.join(' '), phone: tenant.phone, email: tenant.email, nationalId: '' },
      onSubmit: raw => Api.updateTenant(tenant.id, tenantBody(raw)),
      success: 'Tenant updated.'
    };
  }
  return {
    title: 'Register tenant',
    submitLabel: 'Register',
    fields: tenantFields,
    onSubmit: raw => Api.createTenant(tenantBody(raw)),
    success: 'Tenant registered.'
  };
}

export function leaseForm(data) {
  const isNew = values => values.tenantId === NEW_TENANT;
  return {
    title: 'Create lease',
    submitLabel: 'Create lease',
    wide: true,
    fields: [
      {
        name: 'tenantId', label: 'Tenant', type: 'select', required: true, wide: true,
        options: [
          ...data.tenants.map(t => ({ value: t.id, label: t.name })),
          { value: NEW_TENANT, label: 'New tenant…' }
        ]
      },
      { name: 'newFirstName', label: 'First name', required: true, when: isNew },
      { name: 'newLastName', label: 'Last name', required: true, when: isNew },
      { name: 'newPhone', label: 'Phone', required: true, when: isNew },
      { name: 'newEmail', label: 'Email', type: 'email', required: true, when: isNew },
      { name: 'newNationalId', label: 'National ID', when: isNew, wide: true },
      {
        name: 'unitId', label: 'Unit', type: 'select', required: true, wide: true,
        options: data.units.map(u => ({
          value: u.id,
          label: `${u.unitNumber} · ${propertyName(data, u.propertyId)} (${label(u.status)})`
        }))
      },
      { name: 'startDate', label: 'Start date', type: 'date', required: true },
      { name: 'endDate', label: 'End date (optional)', type: 'date' },
      { name: 'rentAmount', label: 'Rent (KSh)', type: 'number', required: true, min: 0.01, step: '0.01' },
      { name: 'rentFrequency', label: 'Paid', type: 'select', required: true, options: RENT_FREQUENCIES },
      { name: 'depositRequired', label: 'Deposit (KSh)', type: 'number', required: true, step: '0.01' },
      { name: 'dueDayOrRule', label: 'Due-day note (optional)', wide: true }
    ],
    values: { startDate: todayISO(), rentFrequency: 'MONTHLY', depositRequired: 0 },
    onSubmit: raw => {
      if (raw.endDate && raw.endDate < raw.startDate) {
        throw new Error('The end date must be after the start date.');
      }
      const newTenant = raw.tenantId === NEW_TENANT ? {
        firstName: raw.newFirstName.trim(),
        lastName: raw.newLastName.trim(),
        phone: raw.newPhone.trim(),
        email: raw.newEmail.trim(),
        nationalId: raw.newNationalId.trim() || null
      } : null;

      return Api.createLease({
        unitId: Number(raw.unitId),
        tenantId: newTenant ? null : Number(raw.tenantId),
        newTenant,
        startDate: raw.startDate,
        endDate: raw.endDate || null,
        rentAmount: Number(raw.rentAmount),
        rentFrequency: raw.rentFrequency,
        dueDayOrRule: raw.dueDayOrRule.trim() || null,
        depositRequired: Number(raw.depositRequired)
      });
    },
    success: 'Lease created. The first rent charge has been added.'
  };
}

export function paymentForm(data) {
  // Active leases first.
  const leases = [...data.leases].sort((a, b) =>
    (a.status === 'ACTIVE' ? 0 : 1) - (b.status === 'ACTIVE' ? 0 : 1));
  return {
    title: 'Record payment',
    submitLabel: 'Record payment',
    fields: [
      {
        name: 'leaseId', label: 'Lease', type: 'select', required: true, wide: true,
        options: leases.map(l => ({ value: l.id, label: `${leaseLabel(l)} (${label(l.status)})` }))
      },
      { name: 'amount', label: 'Amount (KSh)', type: 'number', required: true, step: '0.01', min: 0.01 },
      { name: 'paymentMethod', label: 'Method', type: 'select', required: true, options: PAYMENT_METHODS },
      { name: 'reference', label: 'Reference', required: true },
      { name: 'notes', label: 'Notes', type: 'textarea', wide: true }
    ],
    values: { paymentMethod: 'MPESA' },
    onSubmit: raw => {
      const lease = data.leases.find(l => String(l.id) === String(raw.leaseId));
      return Api.createPayment({
        tenantId: lease.tenantId,
        leaseId: Number(raw.leaseId),
        amount: Number(raw.amount),
        paymentMethod: raw.paymentMethod,
        reference: raw.reference.trim(),
        notes: raw.notes.trim() || null
      });
    },
    success: 'Payment recorded.'
  };
}

export function chargeForm(data, presetLeaseId = '') {
  const month = monthKeyFor(0);
  return {
    title: 'Add rent charge',
    submitLabel: 'Add charge',
    fields: [
      {
        name: 'leaseId', label: 'Lease', type: 'select', required: true, wide: true,
        options: data.leases.map(l => ({ value: l.id, label: leaseLabel(l) }))
      },
      { name: 'chargeType', label: 'Type', type: 'select', required: true, options: CHARGE_TYPES },
      { name: 'amount', label: 'Amount (KSh)', type: 'number', required: true, step: '0.01', min: 0.01 },
      { name: 'periodStart', label: 'Period start', type: 'date', required: true },
      { name: 'periodEnd', label: 'Period end', type: 'date', required: true },
      { name: 'dueDate', label: 'Due date', type: 'date', required: true },
      { name: 'description', label: 'Description (required for utilities and other)', wide: true }
    ],
    values: {
      leaseId: presetLeaseId || '',
      chargeType: 'UTILITY',
      periodStart: `${month}-01`,
      periodEnd: lastDayOf(month),
      dueDate: `${month}-01`
    },
    onSubmit: raw => {
      const description = raw.description.trim();
      if (raw.chargeType !== 'RENT' && !description) {
        throw new Error('Enter a description for utility and other charges, for example "Water – October".');
      }
      if (raw.periodEnd < raw.periodStart) {
        throw new Error('The period end must be on or after the period start.');
      }
      return Api.createCharge({
        leaseId: Number(raw.leaseId),
        periodStart: raw.periodStart,
        periodEnd: raw.periodEnd,
        dueDate: raw.dueDate,
        amount: Number(raw.amount),
        chargeType: raw.chargeType,
        description: description || null
      });
    },
    success: 'Charge added.'
  };
}

export function maintenanceForm(request) {
  return {
    title: 'Update request',
    submitLabel: 'Save',
    fields: [
      { name: 'status', label: 'Status', type: 'select', required: true, wide: true, options: MAINTENANCE_STATUSES },
      { name: 'cost', label: 'Cost (KSh, optional)', type: 'number', step: '0.01', min: 0 }
    ],
    values: { status: request.status, cost: request.cost ?? '' },
    onSubmit: raw => Api.updateMaintenance(request.id, {
      status: raw.status,
      cost: raw.cost === '' ? null : Number(raw.cost)
    }),
    success: 'Request updated.'
  };
}

export { unitsOfProperty };
