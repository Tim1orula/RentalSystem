import { Card, DataTable, PageHead } from '../components/ui.jsx';
import { useApp } from '../context.jsx';
import { money, monthKeyFor, monthOf, num, sum } from '../format.js';
import { isOpenCharge, leasesOfProperty, unitsOfProperty } from '../logic.js';

export default function Reports() {
  const { data } = useApp();
  const current = monthKeyFor(0);

  const rows = data.properties.map(p => {
    const units = unitsOfProperty(data, p.id);
    const leaseIds = leasesOfProperty(data, p.id).map(l => l.id);
    const due = data.charges.filter(c =>
      c.chargeType === 'RENT' && c.status !== 'VOID' && monthOf(c.dueDate) === current
      && leaseIds.some(id => String(id) === String(c.leaseId)));
    return {
      id: p.id,
      name: p.name,
      units: units.length,
      occupied: units.filter(u => u.status === 'OCCUPIED').length,
      due: sum(due.map(c => num(c.amount))),
      received: sum((data.paymentsByProperty[p.id] || [])
        .filter(pay => monthOf(pay.paymentDate) === current).map(pay => num(pay.amount))),
      open: sum(data.charges
        .filter(c => isOpenCharge(c) && leaseIds.some(id => String(id) === String(c.leaseId)))
        .map(c => num(c.amount)))
    };
  });

  const total = key => sum(rows.map(r => r[key]));

  const columns = [
    { label: 'Property', render: r => <strong className="text-navy-900">{r.name}</strong>, text: r => r.name },
    { label: 'Units', num: true, render: r => r.units },
    { label: 'Occupied', num: true, render: r => r.occupied },
    { label: 'Rent due', num: true, render: r => money(r.due) },
    { label: 'Received', num: true, render: r => money(r.received) },
    { label: 'Open charges', num: true, render: r => money(r.open) }
  ];

  return (
    <>
      <PageHead title="Reports" subtitle="This month, by property" />
      <Card className="p-0! overflow-hidden">
        <DataTable columns={columns} rows={rows} empty="Add a property to see the report." />
        {rows.length > 0 && (
          <table className="w-full text-left text-sm">
            <tfoot>
              <tr className="border-t border-navy-100 bg-navy-50/60 font-bold text-navy-900">
                <td className="px-5 py-4">Total</td>
                <td className="px-5 py-4 text-right tabular-nums">{total('units')}</td>
                <td className="px-5 py-4 text-right tabular-nums">{total('occupied')}</td>
                <td className="px-5 py-4 text-right tabular-nums">{money(total('due'))}</td>
                <td className="px-5 py-4 text-right tabular-nums">{money(total('received'))}</td>
                <td className="px-5 py-4 text-right tabular-nums">{money(total('open'))}</td>
              </tr>
            </tfoot>
          </table>
        )}
      </Card>
    </>
  );
}
