export default function Toast({ toast }) {
  if (!toast) return null;
  const tone = toast.type === 'error' ? 'bg-rose-600' : 'bg-navy-800';
  return (
    <div key={toast.id} role="status"
      className={`fixed bottom-6 right-6 z-[60] max-w-sm rounded-xl px-5 py-3.5 text-sm font-medium text-white shadow-2xl ${tone}`}>
      {toast.message}
    </div>
  );
}
