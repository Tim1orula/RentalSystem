import { Plus } from 'lucide-react';
import { useApp } from '../context.jsx';
import { Button, Card, DataTable, PageHead, Tag } from '../components/ui.jsx';
import { tenantForm } from '../forms.js';
import { activeLeaseForTenant } from '../logic.js';

export default function Tenants() {
  const { data, openModal } = useApp();

  const columns = [
    { label: 'Name', render: t => <strong className="text-navy-900">{t.name}</strong>, text: t => t.name },
    { label: 'Phone', render: t => t.phone, text: t => t.phone },
    { label: 'Email', render: t => t.email || '—', text: t => t.email || '' },
    {
      label: 'Current unit',
      render: t => {
        const lease = activeLeaseForTenant(data, t.id);
        return lease ? lease.unitNumber : <span className="text-navy-300">None</span>;
      },
      text: t => activeLeaseForTenant(data, t.id)?.unitNumber || ''
    },
    { label: 'Status', render: t => <Tag value={t.status} /> }
  ];

  return (
    <>
      <PageHead title="Tenants" subtitle="Residents and their contact details">
        <Button onClick={() => openModal({ kind: 'form', config: tenantForm() })}><Plus size={18} /> Register tenant</Button>
      </PageHead>
      <Card className="p-0! overflow-hidden">
        <DataTable columns={columns} rows={data.tenants} empty="Tenants appear here once they have an active lease."
          actions={t => (
            <>
              <Button variant="link" onClick={() => openModal({ kind: 'messages', tenant: t })}>Messages</Button>
              <Button variant="link" onClick={() => openModal({ kind: 'form', config: tenantForm(t) })}>Edit</Button>
            </>
          )} />
      </Card>
    </>
  );
}
