import { useState } from 'react';
import { X, Inbox } from 'lucide-react';
import { useApp } from '../context.jsx';
import { STATUS_TONE } from '../constants.js';
import { label } from '../format.js';

const TONES = {
  ok: 'bg-emerald-50 text-emerald-700 ring-emerald-600/20',
  warn: 'bg-amber-50 text-amber-700 ring-amber-600/20',
  bad: 'bg-rose-50 text-rose-700 ring-rose-600/20',
  neutral: 'bg-navy-50 text-navy-500 ring-navy-300/40'
};

export function PageHead({ title, subtitle, children }) {
  return (
    <div className="mb-6 flex flex-wrap items-end justify-between gap-4">
      <div>
        <h1 className="text-2xl font-bold tracking-tight text-navy-900">{title}</h1>
        {subtitle && <p className="mt-1 text-sm text-navy-500">{subtitle}</p>}
      </div>
      {children && <div className="flex flex-wrap items-center gap-3">{children}</div>}
    </div>
  );
}

const BUTTONS = {
  primary: 'bg-brand-500 text-white shadow-sm shadow-brand-500/30 hover:bg-brand-600',
  navy: 'bg-navy-800 text-white hover:bg-navy-700',
  ghost: 'bg-white text-navy-700 ring-1 ring-navy-100 hover:bg-navy-50',
  link: 'px-2 py-1 text-brand-600 hover:bg-brand-50'
};

export function Button({ variant = 'primary', className = '', ...props }) {
  const base = variant === 'link'
    ? 'rounded-lg text-sm font-semibold disabled:opacity-50'
    : 'inline-flex items-center justify-center gap-2 rounded-xl px-4 h-11 text-sm font-semibold transition disabled:opacity-50 disabled:cursor-not-allowed';
  return <button type="button" className={`${base} ${BUTTONS[variant]} ${className}`} {...props} />;
}

export function Card({ className = '', children }) {
  return <div className={`rounded-2xl bg-white p-6 shadow-sm ring-1 ring-navy-100 ${className}`}>{children}</div>;
}

export function CardHead({ title, action }) {
  return (
    <div className="mb-5 flex items-center justify-between gap-3">
      <h2 className="text-base font-semibold text-navy-900">{title}</h2>
      {action}
    </div>
  );
}

export function Tag({ value }) {
  const tone = STATUS_TONE[value] ?? 'neutral';
  return (
    <span className={`inline-flex items-center gap-1.5 whitespace-nowrap rounded-full px-2.5 py-1 text-xs font-semibold ring-1 ${TONES[tone]}`}>
      <span className="h-1.5 w-1.5 rounded-full bg-current" />
      {label(value)}
    </span>
  );
}

export function Kpi({ icon: Icon, title, value, foot, accent = 'brand' }) {
  const accents = {
    brand: 'bg-brand-50 text-brand-600',
    navy: 'bg-navy-100 text-navy-700',
    green: 'bg-emerald-50 text-emerald-600',
    rose: 'bg-rose-50 text-rose-600'
  };
  return (
    <div className="rounded-2xl bg-white p-5 shadow-sm ring-1 ring-navy-100">
      <div className="flex items-center justify-between">
        <span className="text-sm font-medium text-navy-500">{title}</span>
        <span className={`grid h-10 w-10 place-items-center rounded-xl ${accents[accent]}`}>
          <Icon size={19} strokeWidth={2} />
        </span>
      </div>
      <div className="mt-4 text-3xl font-bold tracking-tight text-navy-900 tabular-nums">{value}</div>
      <div className="mt-1 text-xs text-navy-500">{foot}</div>
    </div>
  );
}

// Compares this month with last month. "upIsGood" flips the colour for things like dues.
export function Delta({ current, previous, upIsGood = true }) {
  if (!previous) return <span className="text-xs text-navy-500">No earlier data</span>;
  const change = (current - previous) / previous * 100;
  if (Math.abs(change) < 0.05) return <span className="text-xs text-navy-500">No change</span>;
  const up = change > 0;
  const good = up === upIsGood;
  return (
    <span className={`text-xs font-semibold ${good ? 'text-emerald-600' : 'text-rose-600'}`}>
      {up ? '▲' : '▼'} {Math.abs(change).toFixed(1)}% <span className="font-normal text-navy-500">from last month</span>
    </span>
  );
}

export function Empty({ children }) {
  return (
    <div className="flex flex-col items-center justify-center gap-2 px-6 py-14 text-center text-sm text-navy-500">
      <Inbox size={28} className="text-navy-300" />
      <p>{children}</p>
    </div>
  );
}

// Table with the global search box applied. Columns with "text" are searchable.
export function DataTable({ columns, rows, empty = 'Nothing here yet.', actions = null }) {
  const { search } = useApp();
  if (!rows.length) return <Empty>{empty}</Empty>;

  const q = search.trim().toLowerCase();
  const shown = q
    ? rows.filter(row => columns.some(c => c.text && c.text(row).toLowerCase().includes(q)))
    : rows;

  return (
    <div className="overflow-x-auto">
      <table className="w-full text-left text-sm">
        <thead>
          <tr className="border-b border-navy-100 bg-navy-50/60 text-xs font-semibold uppercase tracking-wide text-navy-500">
            {columns.map(c => (
              <th key={c.label} className={`whitespace-nowrap px-5 py-3 ${c.num ? 'text-right' : ''}`}>{c.label}</th>
            ))}
            {actions && <th className="px-5 py-3" />}
          </tr>
        </thead>
        <tbody className="divide-y divide-navy-100">
          {shown.length === 0 && (
            <tr><td colSpan={columns.length + (actions ? 1 : 0)} className="px-5 py-10 text-center text-navy-500">No matches for your search.</td></tr>
          )}
          {shown.map((row, index) => (
            <tr key={row.id ?? index} className="transition hover:bg-navy-50/50">
              {columns.map(c => (
                <td key={c.label} className={`px-5 py-4 text-navy-700 ${c.num ? 'text-right tabular-nums' : ''}`}>{c.render(row)}</td>
              ))}
              {actions && <td className="whitespace-nowrap px-5 py-4 text-right">{actions(row)}</td>}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export function Modal({ title, onClose, children, wide = false }) {
  return (
    <div className="fixed inset-0 z-50 grid place-items-center bg-navy-900/50 p-4 backdrop-blur-sm" onMouseDown={e => { if (e.target === e.currentTarget) onClose(); }}>
      <div className={`max-h-[90vh] w-full ${wide ? 'max-w-4xl' : 'max-w-lg'} overflow-y-auto rounded-2xl bg-white shadow-2xl`}>
        <div className="flex items-center justify-between border-b border-navy-100 px-6 py-4">
          <h2 className="text-lg font-semibold text-navy-900">{title}</h2>
          <button type="button" onClick={onClose} className="rounded-lg p-1 text-navy-500 hover:bg-navy-50" aria-label="Close">
            <X size={20} />
          </button>
        </div>
        {children}
      </div>
    </div>
  );
}

// Generic form. Fields come from forms.js. A field with "when" is only shown, and only
// required, when its condition holds, so hidden fields never block submission.
export function FormDialog({ config, onClose }) {
  const { reload, toast } = useApp();
  // Every field starts as an empty string, so untouched optional fields are never undefined.
  const [values, setValues] = useState(() => ({
    ...Object.fromEntries(config.fields.map(f => [f.name, ''])),
    ...(config.values || {})
  }));
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const set = (name, value) => setValues(prev => ({ ...prev, [name]: value }));
  const visible = config.fields.filter(f => !f.when || f.when(values));

  async function submit(event) {
    event.preventDefault();
    setError('');
    setBusy(true);
    try {
      await config.onSubmit(values);
      onClose();
      await reload();
      toast(config.success);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  const inputClass = 'w-full rounded-xl border border-navy-100 bg-white px-3.5 py-2.5 text-sm text-navy-900 placeholder:text-navy-300';

  return (
    <Modal title={config.title} onClose={onClose} wide={config.wide}>
      <form onSubmit={submit} className="space-y-5 px-6 py-5">
        <div className="grid gap-4 sm:grid-cols-2">
          {visible.map(field => {
            const id = `f-${field.name}`;
            const span = field.wide ? 'sm:col-span-2' : '';
            const value = values[field.name] ?? '';
            return (
              <label key={field.name} htmlFor={id} className={`flex flex-col gap-1.5 text-sm font-medium text-navy-700 ${span}`}>
                <span>{field.label}{field.required && <span className="text-rose-500"> *</span>}</span>
                {field.type === 'textarea' ? (
                  <textarea id={id} rows={3} className={inputClass} value={value} onChange={e => set(field.name, e.target.value)} />
                ) : field.type === 'select' ? (
                  <select id={id} className={inputClass} required={field.required} value={value} onChange={e => set(field.name, e.target.value)}>
                    <option value="">Choose…</option>
                    {field.options.map(o => <option key={o.value} value={o.value}>{o.label}</option>)}
                  </select>
                ) : (
                  <>
                    <input
                      id={id}
                      type={field.type || 'text'}
                      className={inputClass}
                      required={field.required}
                      value={value}
                      min={field.type === 'number' ? (field.min ?? 0) : undefined}
                      step={field.type === 'number' ? (field.step ?? 'any') : undefined}
                      list={field.suggestions ? `${id}-list` : undefined}
                      onChange={e => set(field.name, e.target.value)}
                    />
                    {field.suggestions && (
                      <datalist id={`${id}-list`}>
                        {field.suggestions.map(s => <option key={s} value={s} />)}
                      </datalist>
                    )}
                  </>
                )}
              </label>
            );
          })}
        </div>

        {error && <p className="rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700 ring-1 ring-rose-200">{error}</p>}

        <div className="flex justify-end gap-3 border-t border-navy-100 pt-5">
          <Button variant="ghost" onClick={onClose}>Cancel</Button>
          <Button type="submit" disabled={busy}>{busy ? 'Saving…' : config.submitLabel || 'Save'}</Button>
        </div>
      </form>
    </Modal>
  );
}
