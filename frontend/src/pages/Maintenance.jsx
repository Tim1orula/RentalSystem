import { useState } from 'react';
import { useApp } from '../context.jsx';
import { Card, DataTable, PageHead, Tag, Button } from '../components/ui.jsx';
import { fmtDate, label, money } from '../format.js';
import { MAINTENANCE_STATUSES } from '../constants.js';
import { maintenanceForm } from '../forms.js';

export default function Maintenance() {
  const { data, openModal } = useApp();
  const [status, setStatus] = useState('');

  const rows = data.maintenance.filter(m => !status || m.status === status);

  const columns = [
    { label: 'Reported', render: m => fmtDate(m.reportedAt) },
    {
      label: 'Unit',
      render: m => (
        <>
          <div className="font-semibold text-navy-900">{m.unitNumber}</div>
          <div className="text-xs text-navy-500">{m.propertyName}</div>
        </>
      ),
      text: m => `${m.unitNumber} ${m.propertyName}`
    },
    {
      label: 'Issue',
      render: m => (
        <div className="max-w-xs">
          <div className="font-semibold text-navy-900">{m.title}</div>
          <div className="truncate text-xs text-navy-500">{m.description || ''}</div>
        </div>
      ),
      text: m => `${m.title} ${m.description || ''}`
    },
    { label: 'Tenant', render: m => m.tenantName || '—' },
    { label: 'Cost', num: true, render: m => (m.cost != null ? money(m.cost) : '—') },
    { label: 'Status', render: m => <Tag value={m.status} /> }
  ];

  return (
    <>
      <PageHead title="Maintenance" subtitle="Requests reported by tenants">
        <select value={status} onChange={e => setStatus(e.target.value)}
          className="h-11 rounded-xl border border-navy-100 bg-white px-3.5 text-sm text-navy-700">
          <option value="">All statuses</option>
          {MAINTENANCE_STATUSES.map(s => <option key={s.value} value={s.value}>{s.label}</option>)}
        </select>
      </PageHead>
      <Card className="p-0! overflow-hidden">
        <DataTable columns={columns} rows={rows} empty="No maintenance requests."
          actions={m => <Button variant="link" onClick={() => openModal({ kind: 'form', config: maintenanceForm(m) })}>Update</Button>} />
      </Card>
    </>
  );
}
