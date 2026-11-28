import { useCallback, useEffect, useState } from 'react';
import { Plus } from 'lucide-react';
import { useApp } from '../context.jsx';
import { Button, Card, DataTable, PageHead } from '../components/ui.jsx';
import { money, fmtDate, fmtDateTime } from '../format.js';
import { methodLabel, propertyName } from '../logic.js';
import { paymentForm } from '../forms.js';
import { Api } from '../api.js';

// Tenant payment reports waiting for the landlord. Confirming records a payment.
function PendingClaims() {
  const { reload, toast } = useApp();
  const [rows, setRows] = useState([]);
  const [busy, setBusy] = useState(null);

  const load = useCallback(() => (
    Api.pendingPaymentClaims()
      .then(setRows)
      .catch(err => toast(err.message, 'error'))
  ), [toast]);

  useEffect(() => { load(); }, [load]);

  async function act(claim, action) {
    setBusy(claim.id);
    try {
      if (action === 'confirm') {
        await Api.confirmPaymentClaim(claim.id);
        toast('Payment confirmed and recorded.');
      } else {
        await Api.rejectPaymentClaim(claim.id);
        toast('Claim rejected.');
      }
      await load();
      await reload();
    } catch (err) {
      toast(err.message, 'error');
    } finally {
      setBusy(null);
    }
  }

  if (rows.length === 0) return null;

  return (
    <Card className="mb-6 p-0! overflow-hidden">
      <div className="flex items-center justify-between border-b border-navy-100 px-5 py-4">
        <h2 className="text-base font-semibold text-navy-900">Payment claims awaiting confirmation</h2>
        <span className="rounded-full bg-amber-50 px-2.5 py-1 text-xs font-semibold text-amber-700 ring-1 ring-amber-600/20">
          {rows.length} pending
        </span>
      </div>
      <div className="overflow-x-auto">
        <table className="w-full text-left text-sm">
          <thead>
            <tr className="border-b border-navy-100 bg-navy-50/60 text-xs font-semibold uppercase tracking-wide text-navy-500">
              <th className="px-5 py-3">Reported</th>
              <th className="px-5 py-3">Tenant</th>
              <th className="px-5 py-3">Unit</th>
              <th className="px-5 py-3 text-right">Amount</th>
              <th className="px-5 py-3">M-Pesa code</th>
              <th className="px-5 py-3" />
            </tr>
          </thead>
          <tbody className="divide-y divide-navy-100">
            {rows.map(c => (
              <tr key={c.id} className="hover:bg-navy-50/50">
                <td className="whitespace-nowrap px-5 py-4 text-navy-700">{fmtDateTime(c.createdAt)}</td>
                <td className="px-5 py-4 font-semibold text-navy-900">{c.tenantName}</td>
                <td className="px-5 py-4 text-navy-700">{c.unitNumber}</td>
                <td className="px-5 py-4 text-right font-semibold tabular-nums text-navy-900">{money(c.amount)}</td>
                <td className="px-5 py-4 font-mono text-xs text-navy-700">{c.reference}</td>
                <td className="whitespace-nowrap px-5 py-4 text-right">
                  <Button variant="link" disabled={busy === c.id} onClick={() => act(c, 'reject')}>Reject</Button>
                  <Button variant="link" disabled={busy === c.id} onClick={() => act(c, 'confirm')}>Confirm</Button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </Card>
  );
}

export default function Payments() {
  const { data, openModal, toast } = useApp();
  const [propertyId, setPropertyId] = useState('');

  const propertyIds = propertyId ? [propertyId] : data.properties.map(p => p.id);
  const rows = propertyIds
    .flatMap(id => (data.paymentsByProperty[id] || []).map(p => ({ ...p, property: propertyName(data, id) })))
    .sort((a, b) => String(b.paymentDate).localeCompare(String(a.paymentDate)));

  function add() {
    if (!data.leases.length) {
      toast('Create a lease before recording a payment.', 'error');
      return;
    }
    openModal({ kind: 'form', config: paymentForm(data) });
  }

  const columns = [
    { label: 'Date', render: p => fmtDate(p.paymentDate) },
    { label: 'Tenant', render: p => <strong className="text-navy-900">{p.tenantName}</strong>, text: p => p.tenantName },
    { label: 'Property', render: p => p.property, text: p => p.property },
    { label: 'Amount', num: true, render: p => <span className="font-semibold text-navy-900">{money(p.amount)}</span> },
    { label: 'Method', render: p => methodLabel(p.paymentMethod) },
    { label: 'Reference', render: p => <span className="font-mono text-xs">{p.reference}</span>, text: p => p.reference }
  ];

  return (
    <>
      <PageHead title="Payments" subtitle="Every payment received, newest first">
        <select value={propertyId} onChange={e => setPropertyId(e.target.value)}
          className="h-11 rounded-xl border border-navy-100 bg-white px-3.5 text-sm text-navy-700">
          <option value="">All properties</option>
          {data.properties.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}
        </select>
        <Button onClick={add}><Plus size={18} /> Record payment</Button>
      </PageHead>
      <PendingClaims />
      <Card className="p-0! overflow-hidden">
        <DataTable columns={columns} rows={rows} empty="No payments recorded yet." />
      </Card>
    </>
  );
}
