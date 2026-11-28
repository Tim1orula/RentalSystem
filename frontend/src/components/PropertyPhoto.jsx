import { useEffect, useState } from 'react';
import { Building2, X } from 'lucide-react';
import { fetchPropertyImage } from '../api.js';

// Shows the property's photo, or a placeholder when there is none. The photo is fetched with
// the signed-in user's token, so it is never public. Tapping the photo opens the whole image,
// uncropped. refreshKey forces a reload after an upload.
export default function PropertyPhoto({ propertyId, hasImage, className = '', refreshKey = 0 }) {
  const [src, setSrc] = useState(null);
  const [open, setOpen] = useState(false);

  useEffect(() => {
    if (!hasImage || !propertyId) {
      setSrc(null);
      return undefined;
    }
    let url = null;
    let cancelled = false;
    fetchPropertyImage(propertyId)
      .then(objectUrl => {
        if (cancelled) {
          if (objectUrl) URL.revokeObjectURL(objectUrl);
          return;
        }
        url = objectUrl;
        setSrc(objectUrl);
      })
      .catch(() => setSrc(null));
    return () => {
      cancelled = true;
      if (url) URL.revokeObjectURL(url);
    };
  }, [propertyId, hasImage, refreshKey]);

  // Escape closes the full-size view.
  useEffect(() => {
    if (!open) return undefined;
    const onKey = event => {
      if (event.key === 'Escape') setOpen(false);
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [open]);

  if (!src) {
    return (
      <div className={`grid place-items-center bg-gradient-to-br from-navy-700 to-navy-900 ${className}`}>
        <Building2 size={56} strokeWidth={1.4} className="text-white/90" />
      </div>
    );
  }

  return (
    <>
      <button type="button" onClick={() => setOpen(true)} aria-label="View the full photo"
        className={`block cursor-zoom-in overflow-hidden ${className}`}>
        <img src={src} alt="" className="h-full w-full object-cover" />
      </button>

      {open && (
        <div role="dialog" aria-modal="true" onClick={() => setOpen(false)}
          className="fixed inset-0 z-[70] flex items-center justify-center bg-black/90 p-4">
          <button type="button" onClick={() => setOpen(false)} aria-label="Close the photo"
            className="absolute right-4 top-4 rounded-full bg-white/10 p-2 text-white hover:bg-white/20">
            <X size={22} />
          </button>
          <img src={src} alt="" onClick={e => e.stopPropagation()}
            className="max-h-[90vh] max-w-[95vw] object-contain" />
        </div>
      )}
    </>
  );
}
