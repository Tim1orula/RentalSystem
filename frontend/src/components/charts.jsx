import {
  ResponsiveContainer, LineChart, Line, AreaChart, Area, BarChart, Bar, PieChart, Pie, Cell,
  XAxis, YAxis, CartesianGrid, Tooltip, Legend
} from 'recharts';
import { money } from '../format.js';

export const CHART_COLORS = {
  orange: '#f97316',
  navy: '#14213d',
  blue: '#3b82f6',
  green: '#22c55e',
  amber: '#f59e0b',
  rose: '#f43f5e',
  grid: '#e4eaf4',
  axis: '#94a6c4'
};

const axisProps = { stroke: CHART_COLORS.axis, tickLine: false, axisLine: false, fontSize: 12 };
const tooltipProps = {
  contentStyle: { borderRadius: 12, border: '1px solid #e4eaf4', boxShadow: '0 8px 24px rgba(12,21,40,.08)', fontSize: 13 },
  cursor: { fill: '#f3f6fb' }
};

export function CollectionsChart({ labels, series }) {
  const rows = labels.map((label, i) => {
    const row = { label };
    series.forEach(s => { row[s.name] = s.values[i]; });
    return row;
  });
  return (
    <ResponsiveContainer width="100%" height={260}>
      <LineChart data={rows} margin={{ top: 8, right: 12, left: 0, bottom: 0 }}>
        <CartesianGrid vertical={false} stroke={CHART_COLORS.grid} />
        <XAxis dataKey="label" {...axisProps} />
        <YAxis {...axisProps} tickFormatter={v => (v >= 1000 ? Math.round(v / 1000) + 'k' : v)} />
        <Tooltip {...tooltipProps} formatter={v => money(v)} />
        <Legend iconType="circle" wrapperStyle={{ fontSize: 12 }} />
        {series.map(s => (
          <Line key={s.name} type="monotone" dataKey={s.name} stroke={s.color} strokeWidth={2.5} dot={false} />
        ))}
      </LineChart>
    </ResponsiveContainer>
  );
}

export function RevenueBars({ labels, received, due }) {
  const rows = labels.map((label, i) => ({ label, Received: received[i], Due: due[i] }));
  return (
    <ResponsiveContainer width="100%" height={260}>
      <BarChart data={rows} margin={{ top: 8, right: 8, left: 0, bottom: 0 }}>
        <CartesianGrid vertical={false} stroke={CHART_COLORS.grid} />
        <XAxis dataKey="label" {...axisProps} />
        <YAxis {...axisProps} tickFormatter={v => (v >= 1000 ? Math.round(v / 1000) + 'k' : v)} />
        <Tooltip {...tooltipProps} formatter={v => money(v)} />
        <Legend iconType="circle" wrapperStyle={{ fontSize: 12 }} />
        <Bar dataKey="Due" fill={CHART_COLORS.navy} radius={[6, 6, 0, 0]} />
        <Bar dataKey="Received" fill={CHART_COLORS.orange} radius={[6, 6, 0, 0]} />
      </BarChart>
    </ResponsiveContainer>
  );
}

export function RateArea({ labels, rates }) {
  const rows = labels.map((label, i) => ({ label, rate: Math.round(rates[i]) }));
  return (
    <ResponsiveContainer width="100%" height={220}>
      <AreaChart data={rows} margin={{ top: 8, right: 8, left: 0, bottom: 0 }}>
        <defs>
          <linearGradient id="rateFill" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stopColor={CHART_COLORS.orange} stopOpacity={0.35} />
            <stop offset="100%" stopColor={CHART_COLORS.orange} stopOpacity={0} />
          </linearGradient>
        </defs>
        <CartesianGrid vertical={false} stroke={CHART_COLORS.grid} />
        <XAxis dataKey="label" {...axisProps} />
        <YAxis {...axisProps} domain={[0, 100]} tickFormatter={v => v + '%'} />
        <Tooltip {...tooltipProps} formatter={v => v + '%'} />
        <Area type="monotone" dataKey="rate" stroke={CHART_COLORS.orange} strokeWidth={2.5} fill="url(#rateFill)" />
      </AreaChart>
    </ResponsiveContainer>
  );
}

export function UnitsDonut({ segments }) {
  const total = segments.reduce((s, x) => s + x.value, 0);
  return (
    <div className="relative mx-auto h-56 w-56">
      <ResponsiveContainer width="100%" height="100%">
        <PieChart>
          <Pie data={segments} dataKey="value" nameKey="name" innerRadius="68%" outerRadius="100%" paddingAngle={2} stroke="none">
            {segments.map(s => <Cell key={s.name} fill={s.color} />)}
          </Pie>
          <Tooltip {...tooltipProps} />
        </PieChart>
      </ResponsiveContainer>
      <div className="pointer-events-none absolute inset-0 grid place-items-center text-center">
        <div>
          <div className="text-3xl font-bold text-navy-900">{total}</div>
          <div className="text-xs text-navy-500">units</div>
        </div>
      </div>
    </div>
  );
}
