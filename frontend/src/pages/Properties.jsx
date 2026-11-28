import { useState } from 'react';
import { MapPin, Pencil, Plus, LayoutGrid } from 'lucide-react';
import PropertyPhoto from '../components/PropertyPhoto.jsx';
import { uploadPropertyImage, removePropertyImage } from '../api.js';
import { useApp } from '../context.jsx';
import { Button, Empty, PageHead } from '../components/ui.jsx';
import { propertyForm, propertyRenameForm } from '../forms.js';
import { unitsOfProperty } from '../logic.js';

export default function Properties() {
  const { data, search, openModal, reload, toast } = useApp();
  const [photoKey, setPhotoKey] = useState(0);

  async function onRemovePhoto(property) {
    try {
      await removePropertyImage(property.id);
      toast('Photo removed.');
      setPhotoKey(k => k + 1);
      await reload();
    } catch (err) {
      toast(err.message, 'error');
    }
  }

  async function onPickPhoto(property, event) {
    const file = event.target.files && event.target.files[0];
    event.target.value = '';
    if (!file) return;
    try {
      await uploadPropertyImage(property.id, file);
      toast('Photo saved.');
      setPhotoKey(k => k + 1);
      await reload();
    } catch (err) {
      toast(err.message, 'error');
    }
  }
  const q = search.trim().toLowerCase();
  const properties = data.properties.filter(p =>
    !q || `${p.name} ${p.address}`.toLowerCase().includes(q));

  return (
    <>
      <PageHead title="Properties" subtitle="Manage your rental properties">
        <Button onClick={() => openModal({ kind: 'form', config: propertyForm() })}>
          <Plus size={18} /> Add property
        </Button>
      </PageHead>

      {data.properties.length === 0 && <Empty>No properties yet. Add your first property to get started.</Empty>}
      {data.properties.length > 0 && properties.length === 0 && <Empty>No properties match your search.</Empty>}

      <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-3">
        {properties.map(p => {
          const units = unitsOfProperty(data, p.id);
          const occupied = units.filter(u => u.status === 'OCCUPIED').length;
          const percent = units.length ? Math.round(occupied / units.length * 100) : 0;
          return (
            <article key={p.id} className="overflow-hidden rounded-2xl bg-white shadow-sm ring-1 ring-navy-100 transition hover:shadow-md">
              <div className="relative h-40 overflow-hidden">
                <PropertyPhoto propertyId={p.id} hasImage={p.hasImage} refreshKey={photoKey} className="h-40 w-full" />
                <label className="absolute bottom-3 right-3 cursor-pointer rounded-lg bg-white/90 px-3 py-1.5 text-xs font-semibold text-navy-800 shadow hover:bg-white">
                  {p.hasImage ? 'Change photo' : 'Add photo'}
                  <input type="file" accept="image/jpeg,image/png,image/webp" className="hidden"
                    onChange={e => onPickPhoto(p, e)} />
                </label>
                {p.hasImage && (
                  <button type="button" onClick={() => onRemovePhoto(p)}
                    className="absolute bottom-3 left-3 rounded-lg bg-white/90 px-3 py-1.5 text-xs font-semibold text-rose-700 shadow hover:bg-white">
                    Remove
                  </button>
                )}
              </div>
              <div className="p-5">
                <div className="flex items-start justify-between gap-3">
                  <h2 className="text-lg font-bold text-navy-900">{p.name}</h2>
                </div>
                <p className="mt-1 flex items-center gap-1.5 text-sm text-navy-500">
                  <MapPin size={15} /> {p.address}
                </p>
                <div className="mt-4 flex items-center gap-4 text-sm text-navy-600">
                  <span className="inline-flex items-center gap-1.5"><LayoutGrid size={15} />{units.length} units</span>
                  <span className="inline-flex items-center gap-1.5 font-semibold text-brand-600">{percent}% occupied</span>
                </div>
                <div className="mt-5 flex gap-3">
                  <a href="#units" className="inline-flex h-10 flex-1 items-center justify-center rounded-xl bg-navy-800 text-sm font-semibold text-white hover:bg-navy-700">
                    View units
                  </a>
                  <Button variant="ghost" className="h-10" onClick={() => openModal({ kind: 'form', config: propertyRenameForm(p) })}>
                    <Pencil size={15} /> Rename
                  </Button>
                </div>
              </div>
            </article>
          );
        })}
      </div>
    </>
  );
}
