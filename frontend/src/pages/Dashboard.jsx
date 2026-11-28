import { useState } from 'react';
import { Wallet, CalendarClock, AlertCircle, Home, Plus } from 'lucide-react';
import { useApp } from '../context.jsx';
import { Button, Card, CardHead, Delta, Empty, Kpi, PageHead, Tag } from '../components/ui.jsx';
import { CollectionsChart, RevenueBars, RateArea, UnitsDonut, CHART_COLORS } from '../components/charts.jsx';
import { money, fmtDate, monthKeyFor, monthKeysBack, monthLabel, num, sum } from '../format.js';
import {
  allPayments, isOpenCharge, methodLabel, receivedInMonth, rentDueInMonth
} from '../logic.js';
import { propertyForm } from '../forms.js';

const SERIES = [CHART_COLORS.orange, CHART_COLORS.navy, CHART_COLORS.blue, CHART_COLORS.green, CHART_COLORS.amber];

export default function Dashboard() {
  const { data, openModal } = useApp();
  const [range, setRange] = useState(6);

  const current = monthKeyFor(0);
  const previous = monthKeyFor(1);
  const payments = allPayments(data);

  const received = receivedInMonth(payments, current);
  const receivedPrevious = receivedInMonth(payments, previous);
  const dueThisMonth = rentDueInMonth(data.charges, current);
  const expected = sum(dueThisMonth.map(c => num(c.amount)));
  const openCharges = data.charges.filter(isOpenCharge);
  const openTotal = sum(openCharges.map(c => num(c.amount)));
  const occupied = data.units.filter(u => u.status === 'OCCUPIED').length;
  const occupancy = data.units.length ? Math.round(occupied / data.units.length * 100) : 0;

  // Collections by property over the selected range.
  const rangeMonths = monthKeysBack(range);
  const series = data.properties.map((p, i) => ({
    name: p.name,
    color: SERIES[i % SERIES.length],
    values: rangeMonths.map(m => receivedInMonth(data.paymentsByProperty[p.id] || [], m))
  }));

  // Six-month income: received against due.
  const sixMonths = monthKeysBack(6);
  const sixLabels = sixMonths.map(monthLabel);
  const receivedSix = sixMonths.map(m => receivedInMonth(payments, m));
  const dueSix = sixMonths.map(m => sum(rentDueInMonth(data.charges, m).map(c => num(c.amount))));
  const rates = sixMonths.map((_, i) => (dueSix[i] ? Math.min(100, receivedSix[i] / dueSix[i] * 100) : 0));

  const countUnits = status => data.units.filter(u => u.status === status).length;
  const segments = [
    { name: 'Occupied', value: countUnits('OCCUPIED'), color: CHART_COLORS.orange },
    { name: 'Available', value: countUnits('AVAILABLE'), color: CHART_COLORS.blue },
    { name: 'Maintenance', value: countUnits('MAINTENANCE'), color: CHART_COLORS.amber }
  ];

  const recentPayments = [...payments]
    .sort((a, b) => String(b.paymentDate).localeCompare(String(a.paymentDate)))
    .slice(0, 5);
  const openMaintenance = data.maintenance
    .filter(m => m.status === 'OPEN' || m.status === 'IN_PROGRESS')
    .slice(0, 5);

  return (
    <>
      <PageHead title="Dashboard" subtitle="Here's what's happening with your rental business">
        <Button onClick={() => openModal({ kind: 'form', config: propertyForm() })}>
          <Plus size={18} /> Add property
        </Button>
      </PageHead>

      <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-4">
        <Kpi icon={Wallet} title="Received this month" value={money(received)} accent="green"
          foot={<Delta current={received} previous={receivedPrevious} upIsGood />} />
        <Kpi icon={CalendarClock} title="Rent due this month" value={money(expected)} accent="brand"
          foot={`${dueThisMonth.length} rent charge${dueThisMonth.length === 1 ? '' : 's'} this month`} />
        <Kpi icon={AlertCircle} title="Open charges" value={money(openTotal)} accent="rose"
          foot={`${openCharges.length} unpaid or partly paid`} />
        <Kpi icon={Home} title="Occupancy" value={`${occupancy}%`} accent="navy"
          foot={`${occupied} of ${data.units.length} units occupied`} />
      </div>

      <div className="mt-5 grid gap-5 xl:grid-cols-3">
        <Card className="xl:col-span-2">
          <CardHead title="Recent payments" />
          {recentPayments.length === 0 ? <Empty>No payments recorded yet.</Empty> : (
            <ul className="divide-y divide-navy-100">
              {recentPayments.map((p, i) => (
                <li key={i} className="flex items-center justify-between gap-4 py-3.5">
                  <div className="min-w-0">
                    <div className="truncate font-semibold text-navy-900">{p.tenantName}</div>
                    <div className="text-xs text-navy-500">{fmtDate(p.paymentDate)} · {methodLabel(p.paymentMethod)}</div>
                  </div>
                  <div className="flex items-center gap-3">
                    <span className="font-semibold tabular-nums text-navy-900">{money(p.amount)}</span>
                    <Tag value="PAID" />
                  </div>
                </li>
              ))}
            </ul>
          )}
        </Card>

        <Card>
          <CardHead title="Income trend" action={<span className="text-xs text-navy-500">Last 6 months</span>} />
          <RevenueBars labels={sixLabels} received={receivedSix} due={dueSix} />
        </Card>
      </div>

      <div className="mt-5 grid gap-5 xl:grid-cols-3">
        <Card className="xl:col-span-2">
          <CardHead
            title="Collections by property"
            action={
              <select value={range} onChange={e => setRange(Number(e.target.value))}
                className="rounded-lg border border-navy-100 bg-white px-3 py-1.5 text-sm text-navy-700">
                <option value={6}>Last 6 months</option>
                <option value={3}>Last 3 months</option>
              </select>
            }
          />
          {series.length
            ? <CollectionsChart labels={rangeMonths.map(monthLabel)} series={series} />
            : <Empty>Add a property to see collections.</Empty>}
        </Card>

        <Card>
          <CardHead title="Units" />
          <UnitsDonut segments={segments} />
          <div className="mt-4 flex flex-wrap justify-center gap-x-5 gap-y-2 text-sm">
            {segments.map(s => (
              <span key={s.name} className="inline-flex items-center gap-2 text-navy-700">
                <i className="h-2.5 w-2.5 rounded-sm" style={{ background: s.color }} />
                {s.name} <span className="font-semibold text-navy-900">{s.value}</span>
              </span>
            ))}
          </div>
        </Card>
      </div>

      <div className="mt-5 grid gap-5 lg:grid-cols-2">
        <Card>
          <CardHead title="Collection rate" action={<span className="text-xs text-navy-500">Received ÷ due, last 6 months</span>} />
          <RateArea labels={sixLabels} rates={rates} />
        </Card>

        <Card>
          <CardHead title="Open maintenance" />
          {openMaintenance.length === 0 ? <Empty>No open requests.</Empty> : (
            <ul className="divide-y divide-navy-100">
              {openMaintenance.map(m => (
                <li key={m.id} className="flex items-center justify-between gap-4 py-3.5">
                  <div className="min-w-0">
                    <div className="truncate font-semibold text-navy-900">{m.title}</div>
                    <div className="text-xs text-navy-500">{m.unitNumber} · {m.propertyName}</div>
                  </div>
                  <Tag value={m.status} />
                </li>
              ))}
            </ul>
          )}
        </Card>
      </div>
    </>
  );
}
