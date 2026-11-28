import { Plus } from 'lucide-react';
import { useApp } from '../context.jsx';
import { Button, Card, DataTable, PageHead, Tag } from '../components/ui.jsx';
import { fmtDate, label, money } from '../format.js';
import { leaseById, leaseLabel } from '../logic.js';
import { chargeForm } from '../forms.js';

export default function Charges() {
  const { data, openModal, toast, chargeLease, setChargeLease } = useApp();

  const rows = data.charges
    .filter(c => !chargeLease || String(c.leaseId) === String(chargeLease))
    .sort((a, b) => String(b.dueDate).localeCompare(String(a.dueDate)));

  function add() {
    if (!data.leases.length) {
      toast('Create a lease before adding charges.', 'error');
      return;
    }
    openModal({ kind: 'form', config: chargeForm(data, chargeLease) });
  }

  const columns = [
    { label: 'Due', render: c => fmtDate(c.dueDate) },
    {
      label: 'Lease',
      render: c => {
        const lease = leaseById(data, c.leaseId);
        return lease ? leaseLabel(lease) : '—';
      },
      text: c => { const l = leaseById(data, c.leaseId); return l ? leaseLabel(l) : ''; }
    },
    { label: 'Type', render: c => label(c.chargeType) },
    { label: 'Description', render: c => c.description || (c.chargeType === 'RENT' ? 'Rent' : '—') },
    { label: 'Period', render: c => `${fmtDate(c.periodStart)} – ${fmtDate(c.periodEnd)}` },
    { label: 'Amount', num: true, render: c => <span className="font-semibold text-navy-900">{money(c.amount)}</span> },
    { label: 'Status', render: c => <Tag value={c.status} /> }
  ];

  return (
    <>
      <PageHead title="Rent charges" subtitle="Rent and other charges raised against leases">
        <select value={chargeLease} onChange={e => setChargeLease(e.target.value)}
          className="h-11 rounded-xl border border-navy-100 bg-white px-3.5 text-sm text-navy-700">
          <option value="">All leases</option>
          {data.leases.map(l => <option key={l.id} value={l.id}>{leaseLabel(l)}</option>)}
        </select>
        <Button onClick={add}><Plus size={18} /> Add charge</Button>
      </PageHead>
      <Card className="p-0! overflow-hidden">
        <DataTable columns={columns} rows={rows} empty="No rent charges yet." />
      </Card>
    </>
  );
}
