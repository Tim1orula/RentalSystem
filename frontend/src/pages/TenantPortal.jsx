import { useEffect, useRef, useState } from 'react';
import { Home, CalendarDays, Wallet, Smartphone, CheckCircle2, LogOut } from 'lucide-react';
import { Api } from '../api.js';
import { useApp } from '../context.jsx';
import { SAMPLE_TENANT } from '../sampleData.js';
import { Button, Card, CardHead, DataTable, Empty, Tag } from '../components/ui.jsx';
import PropertyPhoto from '../components/PropertyPhoto.jsx';
import Brand from '../components/Brand.jsx';
import { fmtDate, money } from '../format.js';
import { methodLabel } from '../logic.js';

// Tenant home screen. Rent is paid through M-Pesa Paybill; the landlord confirms each payment.
// The app does not process payments itself.
export default function TenantPortal() {
  const { signOut, username, toast, demo } = useApp();
  const [me, setMe] = useState(null);
  const [payments, setPayments] = useState([]);
  const [loadError, setLoadError] = useState('');
  const [claim, setClaim] = useState({ amount: '', code: '' });
  const [sending, setSending] = useState(false);
  const [claimed, setClaimed] = useState(false);
  const loaded = useRef(false);
  const [requests, setRequests] = useState([]);
  const [issue, setIssue] = useState({ title: '', description: '' });
  const [sendingIssue, setSendingIssue] = useState(false);
  const requestsLoaded = useRef(false);

  useEffect(() => {
    if (requestsLoaded.current) return;
    requestsLoaded.current = true;
    if (demo) return;
    Api.tenantMaintenance()
      .then(setRequests)
      .catch(err => toast(err.message, 'error'));
  }, [demo, toast]);

  useEffect(() => {
    if (loaded.current) return;
    loaded.current = true;
    if (demo) {
      setMe(SAMPLE_TENANT.me);
      setPayments(SAMPLE_TENANT.payments);
      setClaim(c => ({ ...c, amount: '' }));
      return;
    }
    Promise.all([Api.tenantMe(), Api.tenantPayments()])
      .then(([profile, history]) => {
        setMe(profile);
        setPayments(history);
        setClaim(c => ({ ...c, amount: profile.outstanding > 0 ? String(profile.outstanding) : '' }));
      })
      .catch(err => setLoadError(err.message));
  }, []);

  async function submitIssue(event) {
    event.preventDefault();
    if (demo) {
      toast('Preview only. Nothing was sent.');
      return;
    }
    setSendingIssue(true);
    try {
      const created = await Api.tenantReportProblem({
        title: issue.title.trim(),
        description: issue.description.trim() || null
      });
      setRequests(list => [created, ...list]);
      setIssue({ title: '', description: '' });
      toast('Request sent to your landlord.');
    } catch (err) {
      toast(err.message, 'error');
    } finally {
      setSendingIssue(false);
    }
  }

  async function submitClaim(event) {
    event.preventDefault();
    if (demo) {
      setClaimed(true);
      toast('Preview only. Nothing was sent.');
      return;
    }
    setSending(true);
    try {
      await Api.tenantPaymentClaim({
        amount: Number(claim.amount),
        mpesaCode: claim.code.trim().toUpperCase()
      });
      setClaimed(true);
      toast('Payment reported. Your landlord will confirm it.');
    } catch (err) {
      toast(err.message, 'error');
    } finally {
      setSending(false);
    }
  }

  const outstanding = me?.outstanding ?? 0;

  return (
    <div className="min-h-screen bg-navy-50">
      <header className="flex items-center justify-between border-b border-navy-100 bg-white px-6 py-4">
        <Brand />
        <div className="flex items-center gap-4">
          <div className="hidden items-center gap-3 rounded-full bg-navy-50 py-1 pl-1 pr-4 sm:flex">
            <span className="grid h-9 w-9 place-items-center rounded-full bg-brand-500 text-xs font-bold text-white">
              {(username || 'T').slice(0, 2).toUpperCase()}
            </span>
            <span className="text-sm font-semibold text-navy-800">{me?.name || username}</span>
          </div>
          <button type="button" onClick={signOut} className="rounded-lg p-2 text-navy-500 hover:bg-navy-50" aria-label="Sign out">
            <LogOut size={18} />
          </button>
        </div>
      </header>

      <main className="mx-auto max-w-5xl space-y-6 px-6 py-8">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-navy-900">Welcome back{me ? `, ${me.name.split(' ')[0]}` : ''}</h1>
          <p className="mt-1 text-sm text-navy-500">Your home, your rent and your payments.</p>
        </div>

        {loadError && (
          <p className="rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700 ring-1 ring-rose-200">
            {loadError}
          </p>
        )}

        <div className="grid gap-5 md:grid-cols-3">
          <Card>
            <div className="flex items-center gap-3 text-sm font-medium text-navy-500">
              <span className="grid h-9 w-9 place-items-center rounded-xl bg-brand-50 text-brand-600"><Home size={18} /></span>
              My property
            </div>
            <PropertyPhoto propertyId={me?.propertyId} hasImage={me?.propertyHasImage} className="mt-4 h-36 w-full rounded-xl" />
            <div className="mt-4 text-lg font-bold text-navy-900">{me?.property || '—'}</div>
            <div className="text-sm text-navy-500">{me?.unit ? `Unit ${me.unit}` : ''}</div>
          </Card>

          <Card>
            <div className="flex items-center gap-3 text-sm font-medium text-navy-500">
              <span className="grid h-9 w-9 place-items-center rounded-xl bg-navy-100 text-navy-700"><CalendarDays size={18} /></span>
              Lease ends
            </div>
            <div className="mt-4 text-lg font-bold text-navy-900">{me?.leaseEnds ? fmtDate(me.leaseEnds) : 'Open-ended'}</div>
          </Card>

          <Card className={outstanding > 0 ? '' : 'bg-emerald-50 ring-emerald-200'}>
            <div className="flex items-center gap-3 text-sm font-medium text-navy-500">
              <span className="grid h-9 w-9 place-items-center rounded-xl bg-white text-emerald-600 shadow-sm"><Wallet size={18} /></span>
              Outstanding balance
            </div>
            <div className="mt-4 text-2xl font-bold tabular-nums text-navy-900">{money(outstanding)}</div>
            {outstanding === 0 && <div className="mt-1 text-sm font-medium text-emerald-700">You are all up to date.</div>}
          </Card>
        </div>

        <div className="grid gap-5 lg:grid-cols-5">
          {/* M-Pesa payment instructions and the payment report form */}
          <Card className="lg:col-span-2">
            <div className="mb-4 flex items-center gap-3">
              <span className="grid h-11 w-11 place-items-center rounded-xl bg-emerald-600 text-white"><Smartphone size={20} /></span>
              <div>
                <h2 className="text-base font-bold text-navy-900">Pay rent with M-Pesa</h2>
                <p className="text-xs text-navy-500">Pay through Lipa na M-Pesa Paybill</p>
              </div>
            </div>

            <dl className="divide-y divide-navy-100 rounded-xl bg-navy-50/70 px-4 text-sm">
              <div className="flex justify-between py-3"><dt className="text-navy-500">Paybill</dt><dd className="font-bold text-navy-900">{me?.paybill || '—'}</dd></div>
              <div className="flex justify-between py-3"><dt className="text-navy-500">Account number</dt><dd className="font-bold text-navy-900">{me?.accountNumber || '—'}</dd></div>
            </dl>

            <ol className="mt-4 list-decimal space-y-1.5 pl-5 text-sm text-navy-600">
              <li>Open M-Pesa and choose Lipa na M-Pesa, then Pay Bill.</li>
              <li>Enter the Paybill and account number above.</li>
              <li>Enter the amount and confirm with your M-Pesa PIN.</li>
              <li>Report the payment below with the M-Pesa code you receive.</li>
            </ol>

            <form onSubmit={submitClaim} className="mt-6 space-y-3 border-t border-navy-100 pt-5">
              {claimed ? (
                <p className="flex items-center gap-2 rounded-xl bg-emerald-50 px-4 py-3 text-sm font-medium text-emerald-700">
                  <CheckCircle2 size={18} /> Payment reported. Your landlord will confirm it shortly.
                </p>
              ) : (
                <>
                  <label className="block text-sm font-medium text-navy-700">
                    Amount paid (KSh)
                    <input type="number" min="1" step="0.01" required value={claim.amount}
                      onChange={e => setClaim(c => ({ ...c, amount: e.target.value }))}
                      className="mt-1.5 w-full rounded-xl border border-navy-100 px-3.5 py-2.5 text-sm" />
                  </label>
                  <label className="block text-sm font-medium text-navy-700">
                    M-Pesa transaction code
                    <input required value={claim.code} placeholder="e.g. QWE1RTY2UI"
                      onChange={e => setClaim(c => ({ ...c, code: e.target.value }))}
                      className="mt-1.5 w-full rounded-xl border border-navy-100 px-3.5 py-2.5 font-mono text-sm uppercase" />
                  </label>
                  <Button type="submit" disabled={sending || !me} className="w-full">
                    {sending ? 'Sending…' : "I've paid"}
                  </Button>
                </>
              )}
            </form>
          </Card>

          <Card className="lg:col-span-3">
            <CardHead title="Recent payments" />
            {payments.length === 0 ? <Empty>No payments recorded yet.</Empty> : (
              <DataTable
                rows={payments}
                columns={[
                  { label: 'Date', render: p => fmtDate(p.paymentDate) },
                  { label: 'Method', render: p => methodLabel(p.paymentMethod) },
                  { label: 'Reference', render: p => <span className="font-mono text-xs">{p.reference}</span> },
                  { label: 'Amount', num: true, render: p => <span className="font-semibold text-navy-900">{money(p.amount)}</span> }
                ]}
              />
            )}
          </Card>
        </div>
        <div className="grid gap-5 lg:grid-cols-5">
          <Card className="lg:col-span-2">
            <CardHead title="Report a problem" />
            <form onSubmit={submitIssue} className="space-y-3">
              <label className="block text-sm font-medium text-navy-700">
                What is wrong?
                <input required maxLength={200} value={issue.title} placeholder="e.g. Leaking kitchen tap"
                  onChange={e => setIssue(i => ({ ...i, title: e.target.value }))}
                  className="mt-1.5 w-full rounded-xl border border-navy-100 px-3.5 py-2.5 text-sm" />
              </label>
              <label className="block text-sm font-medium text-navy-700">
                Details
                <textarea required rows={4} maxLength={2000} value={issue.description}
                  onChange={e => setIssue(i => ({ ...i, description: e.target.value }))}
                  className="mt-1.5 w-full rounded-xl border border-navy-100 px-3.5 py-2.5 text-sm" />
              </label>
              <Button type="submit" disabled={sendingIssue} className="w-full">
                {sendingIssue ? 'Sending…' : 'Send to landlord'}
              </Button>
            </form>
          </Card>

          <Card className="lg:col-span-3">
            <CardHead title="My requests" />
            {requests.length === 0 ? <Empty>You have not reported any problems yet.</Empty> : (
              <ul className="divide-y divide-navy-100">
                {requests.map(r => (
                  <li key={r.id} className="flex items-start justify-between gap-4 py-3.5">
                    <div className="min-w-0">
                      <div className="font-semibold text-navy-900">{r.title}</div>
                      {r.description && <div className="text-xs text-navy-500">{r.description}</div>}
                      <div className="mt-1 text-xs text-navy-400">Reported {fmtDate(r.reportedAt)}</div>
                    </div>
                    <Tag value={r.status} />
                  </li>
                ))}
              </ul>
            )}
          </Card>
        </div>
      </main>
    </div>
  );
}
