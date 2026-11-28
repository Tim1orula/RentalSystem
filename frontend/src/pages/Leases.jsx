import { Plus } from 'lucide-react';
import { useApp } from '../context.jsx';
import { Button, Card, DataTable, PageHead, Tag } from '../components/ui.jsx';
import { fmtDate, label, money } from '../format.js';
import { leaseForm } from '../forms.js';

export default function Leases() {
  const { data, openModal, toast, setChargeLease } = useApp();

  function add() {
    if (!data.units.length) {
      toast('Add a unit before creating a lease.', 'error');
      return;
    }
    openModal({ kind: 'form', config: leaseForm(data) });
  }

  const columns = [
    { label: 'Tenant', render: l => <strong className="text-navy-900">{l.tenantName}</strong>, text: l => l.tenantName },
    { label: 'Unit', render: l => l.unitNumber, text: l => l.unitNumber },
    {
      label: 'Period',
      render: l => `${fmtDate(l.startDate)} – ${l.endDate ? fmtDate(l.endDate) : 'open'}`
    },
    {
      label: 'Rent', num: true,
      render: l => <>{money(l.rentAmount)} <span className="text-navy-500">{label(l.rentFrequency).toLowerCase()}</span></>
    },
    { label: 'Status', render: l => <Tag value={l.status} /> }
  ];

  return (
    <>
      <PageHead title="Leases" subtitle="Who lives where, and on what terms">
        <Button onClick={add}><Plus size={18} /> New lease</Button>
      </PageHead>
      <Card className="p-0! overflow-hidden">
        <DataTable columns={columns} rows={data.leases} empty="No leases yet. Create one for a tenant and unit."
          actions={l => (
            <>
              <Button variant="link" onClick={() => { setChargeLease(String(l.id)); window.location.hash = '#charges'; }}>Charges</Button>
            </>
          )} />
      </Card>
    </>
  );
}
