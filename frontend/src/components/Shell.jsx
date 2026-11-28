import { useState } from 'react';
import {
  LayoutDashboard, Building2, DoorOpen, Users, KeyRound, Wallet, Receipt,
  BarChart3, Wrench, LogOut, Menu, Search
} from 'lucide-react';
import { useApp } from '../context.jsx';
import Brand from './Brand.jsx';

const NAV = [
  { page: 'dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { section: 'Portfolio' },
  { page: 'properties', label: 'Properties', icon: Building2 },
  { page: 'units', label: 'Units', icon: DoorOpen },
  { section: 'Residents' },
  { page: 'tenants', label: 'Tenants', icon: Users },
  { page: 'leases', label: 'Leases', icon: KeyRound },
  { section: 'Finance' },
  { page: 'payments', label: 'Payments', icon: Wallet },
  { page: 'charges', label: 'Rent charges', icon: Receipt },
  { page: 'reports', label: 'Reports', icon: BarChart3 },
  { section: 'Operations' },
  { page: 'maintenance', label: 'Maintenance', icon: Wrench }
];

function NavLinks({ page, compact = false }) {
  return NAV.map((item, i) => {
    if (item.section) {
      return compact ? null : (
        <div key={`s${i}`} className="px-3 pb-2 pt-6 text-[11px] font-semibold uppercase tracking-widest text-navy-300">
          {item.section}
        </div>
      );
    }
    const active = page === item.page;
    const Icon = item.icon;
    return (
      <a
        key={item.page}
        href={`#${item.page}`}
        className={`flex items-center gap-3 whitespace-nowrap rounded-xl px-3 py-2.5 text-sm font-medium transition ${
          active
            ? 'bg-brand-500 text-white shadow-md shadow-brand-500/30'
            : 'text-navy-300 hover:bg-white/5 hover:text-white'
        }`}
      >
        <Icon size={18} strokeWidth={2} />
        <span>{item.label}</span>
      </a>
    );
  });
}

export default function Shell({ page, children }) {
  const { username, search, setSearch, signOut } = useApp();
  const [collapsed, setCollapsed] = useState(false);
  const initials = (username || 'LL').slice(0, 2).toUpperCase();

  return (
    <div className="flex h-screen flex-col bg-navy-50 md:flex-row">
      {/* Desktop sidebar */}
      <aside className={`hidden shrink-0 flex-col bg-navy-800 px-4 py-6 transition-all md:flex ${collapsed ? 'w-20' : 'w-64'}`}>
        <div className={`mb-6 px-2 ${collapsed ? 'flex justify-center' : ''}`}>
          {collapsed ? (
            <span className="grid h-9 w-9 place-items-center rounded-xl bg-brand-500 text-white font-bold">R</span>
          ) : (
            <Brand tone="dark" />
          )}
        </div>
        <nav className="flex-1 space-y-1 overflow-y-auto">
          {collapsed
            ? NAV.filter(i => i.page).map(item => {
                const Icon = item.icon;
                const active = page === item.page;
                return (
                  <a key={item.page} href={`#${item.page}`} title={item.label}
                    className={`grid h-11 place-items-center rounded-xl transition ${active ? 'bg-brand-500 text-white' : 'text-navy-300 hover:bg-white/5 hover:text-white'}`}>
                    <Icon size={18} />
                  </a>
                );
              })
            : <NavLinks page={page} />}
        </nav>
        <button type="button" onClick={signOut}
          className={`mt-4 flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium text-navy-300 hover:bg-white/5 hover:text-white ${collapsed ? 'justify-center' : ''}`}>
          <LogOut size={18} />
          {!collapsed && <span>Sign out</span>}
        </button>
      </aside>

      <div className="flex min-w-0 flex-1 flex-col">
        <header className="flex h-16 shrink-0 items-center gap-4 border-b border-navy-100 bg-white px-4 md:px-6">
          <button type="button" onClick={() => setCollapsed(c => !c)}
            className="hidden rounded-lg p-2 text-navy-500 hover:bg-navy-50 md:block" aria-label="Toggle sidebar">
            <Menu size={20} />
          </button>
          <div className="md:hidden">
            <Brand />
          </div>

          <label className="relative hidden max-w-md flex-1 md:block">
            <Search size={16} className="pointer-events-none absolute left-3.5 top-1/2 -translate-y-1/2 text-navy-300" />
            <input
              type="search"
              value={search}
              onChange={e => setSearch(e.target.value)}
              placeholder="Search this page…"
              className="h-10 w-full rounded-xl border-0 bg-navy-50 pl-10 pr-4 text-sm text-navy-900 placeholder:text-navy-300 focus:bg-white focus:ring-2 focus:ring-brand-500/30"
            />
          </label>

          <div className="ml-auto flex items-center gap-3">
            <div className="flex items-center gap-3 rounded-full bg-navy-50 py-1 pl-1 pr-4">
              <span className="grid h-9 w-9 place-items-center rounded-full bg-navy-800 text-xs font-bold text-white">{initials}</span>
              <span className="hidden text-sm font-semibold text-navy-800 sm:block">{username || 'Landlord'}</span>
            </div>
            <button type="button" onClick={signOut} className="rounded-lg p-2 text-navy-500 hover:bg-navy-50 md:hidden" aria-label="Sign out">
              <LogOut size={18} />
            </button>
          </div>
        </header>

        {/* Mobile navigation: a horizontal strip under the header */}
        <nav className="flex gap-1 overflow-x-auto border-b border-navy-100 bg-navy-800 px-3 py-2 md:hidden">
          {NAV.filter(i => i.page).map(item => {
            const Icon = item.icon;
            const active = page === item.page;
            return (
              <a key={item.page} href={`#${item.page}`}
                className={`flex shrink-0 items-center gap-2 rounded-lg px-3 py-2 text-xs font-medium ${active ? 'bg-brand-500 text-white' : 'text-navy-300'}`}>
                <Icon size={15} />{item.label}
              </a>
            );
          })}
        </nav>

        <main className="flex-1 overflow-y-auto px-4 py-6 md:px-8 md:py-8">
          <div className="mx-auto max-w-7xl">{children}</div>
        </main>
      </div>
    </div>
  );
}
