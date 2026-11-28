import { useState } from 'react';
import { Plus } from 'lucide-react';
import { useApp } from '../context.jsx';
import { Button, Card, DataTable, PageHead, Tag } from '../components/ui.jsx';
import { money } from '../format.js';
import { propertyName } from '../logic.js';
import { unitForm } from '../forms.js';

export default function Units() {
  const { data, openModal, toast } = useApp();
  const [propertyId, setPropertyId] = useState('');

  const rows = data.units.filter(u => !propertyId || String(u.propertyId) === String(propertyId));

  function add() {
    if (!data.properties.length) {
      toast('Add a property before adding units.', 'error');
      return;
    }
    openModal({ kind: 'form', config: unitForm(data) });
  }

  const columns = [
    { label: 'Unit', render: u => <strong className="text-navy-900">{u.unitNumber}</strong>, text: u => u.unitNumber },
    { label: 'Property', render: u => propertyName(data, u.propertyId), text: u => propertyName(data, u.propertyId) },
    { label: 'Type', render: u => u.unitType || '—', text: u => u.unitType || '' },
    { label: 'Default rent', num: true, render: u => money(u.defaultRentAmount) },
    { label: 'Status', render: u => <Tag value={u.status} /> }
  ];

  return (
    <>
      <PageHead title="Units" subtitle="Every unit across your properties">
        <select value={propertyId} onChange={e => setPropertyId(e.target.value)}
          className="h-11 rounded-xl border border-navy-100 bg-white px-3.5 text-sm text-navy-700">
          <option value="">All properties</option>
          {data.properties.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}
        </select>
        <Button onClick={add}><Plus size={18} /> Add unit</Button>
      </PageHead>

      <Card className="p-0! overflow-hidden">
        <DataTable columns={columns} rows={rows} empty="No units yet."
          actions={u => (
            <Button variant="link" onClick={() => openModal({ kind: 'form', config: unitForm(data, u) })}>Edit</Button>
          )} />
      </Card>
    </>
  );
}
