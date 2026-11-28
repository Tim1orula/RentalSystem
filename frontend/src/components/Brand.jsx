export default function Brand({ tone = 'light', size = 'md' }) {
  const box = size === 'lg' ? 'h-12 w-12 rounded-2xl' : 'h-9 w-9 rounded-xl';
  const text = size === 'lg' ? 'text-3xl' : 'text-lg';
  return (
    <div className="flex items-center gap-2.5">
      <span className={`${box} grid place-items-center bg-brand-500 shadow-lg shadow-brand-500/30`}>
        <svg viewBox="0 0 24 24" className="h-[58%] w-[58%] fill-none stroke-white" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
          <path d="M3 11l9-7 9 7" />
          <path d="M5 10v10h14V10" />
          <path d="M10 20v-5h4v5" />
        </svg>
      </span>
      <span className={`${text} font-extrabold tracking-tight ${tone === 'dark' ? 'text-white' : 'text-navy-800'}`}>
        Rent<span className="text-brand-500">Flow</span>
      </span>
    </div>
  );
}
