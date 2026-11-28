import { useCallback, useEffect, useRef, useState } from 'react';
import { Copy, Check } from 'lucide-react';
import { Api } from '../api.js';
import { useApp } from '../context.jsx';
import { NOTIFICATION_ERRORS } from '../constants.js';
import { fmtDateTime, label } from '../format.js';
import { Modal, Button, DataTable, Tag } from './ui.jsx';

// Delivery history for one tenant's notifications, with error codes and HTTP status.
// Failed messages can be sent again, unless they contained a private link.
export function MessagesModal({ tenant, onClose }) {
  const { toast } = useApp();
  const [rows, setRows] = useState(null);
  const [busy, setBusy] = useState(null);
  const requested = useRef(false);

  const load = useCallback(() => (
    Api.tenantNotifications(tenant.id)
      .then(setRows)
      .catch(err => { toast(err.message, 'error'); setRows([]); })
  ), [tenant.id, toast]);

  useEffect(() => {
    if (requested.current) return;
    requested.current = true;
    load();
  }, [load]);

  async function retry(n) {
    setBusy(n.id);
    try {
      await Api.retryNotification(tenant.id, n.id);
      toast('Message queued to send again.');
      await load();
    } catch (err) {
      toast(err.message, 'error');
    } finally {
      setBusy(null);
    }
  }

  const columns = [
    { label: 'Sent', render: n => fmtDateTime(n.createdAt), text: n => fmtDateTime(n.createdAt) },
    { label: 'Type', render: n => label(n.type), text: n => label(n.type) },
    { label: 'Channel', render: n => label(n.channel), text: n => label(n.channel) },
    { label: 'Status', render: n => <Tag value={n.status} />, text: n => n.status },
    { label: 'Attempts', num: true, render: n => n.attempts },
    {
      label: 'Error',
      render: n => n.errorCode ? (
        <div className="max-w-sm">
          <div className="font-semibold text-navy-900">
            {label(n.errorCode)}
            {n.httpStatus && <span className="ml-2 font-normal text-navy-500">HTTP {n.httpStatus}</span>}
          </div>
          <div className="text-xs text-navy-500">{NOTIFICATION_ERRORS[n.errorCode] || ''}</div>
          {n.lastError && <div className="mt-1 text-xs text-navy-400">{n.lastError}</div>}
        </div>
      ) : <span className="text-navy-300">—</span>,
      text: n => n.errorCode || ''
    },
    {
      label: '',
      render: n => n.status === 'FAILED' ? (
        <Button variant="link" disabled={busy === n.id} onClick={() => retry(n)}>Send again</Button>
      ) : null
    }
  ];

  return (
    <Modal title={`Messages for ${tenant.name}`} onClose={onClose} wide>
      <div className="space-y-4 px-6 py-5">
        <p className="text-xs text-navy-500">Newest first. A failed message shows the error code and the HTTP status the provider returned.</p>
        {rows === null
          ? <p className="text-sm text-navy-500">Loading…</p>
          : <DataTable columns={columns} rows={rows} empty="No messages for this tenant yet." />}
      </div>
    </Modal>
  );
}

// First-time landlord profile. Shown when the signed-in account has no landlord profile yet.
export function SetupDialog() {
  const { reload, toast } = useApp();
  const [name, setName] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(event) {
    event.preventDefault();
    setError('');
    setBusy(true);
    try {
      await Api.createLandlord(name.trim());
      await reload();
      toast('Profile created. Welcome to RentFlow.');
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <Modal title="Set up your landlord profile" onClose={() => {}}>
      <form onSubmit={submit} className="space-y-5 px-6 py-5">
        <p className="text-sm text-navy-600">Enter the name your properties and receipts should show.</p>
        <label className="flex flex-col gap-1.5 text-sm font-medium text-navy-700">
          Business name
          <input required maxLength={150} value={name} onChange={e => setName(e.target.value)}
            className="rounded-xl border border-navy-100 px-3.5 py-2.5 text-sm text-navy-900" />
        </label>
        {error && <p className="rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700 ring-1 ring-rose-200">{error}</p>}
        <div className="flex justify-end">
          <Button type="submit" disabled={busy}>{busy ? 'Creating…' : 'Create profile'}</Button>
        </div>
      </form>
    </Modal>
  );
}
