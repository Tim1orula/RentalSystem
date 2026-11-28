import { useEffect, useState } from 'react';
import { useApp } from './context.jsx';
import { PAGE_TITLES } from './constants.js';
import AuthPage, { ResetPasswordPage } from './pages/Auth.jsx';
import LandingPage from './pages/Landing.jsx';
import TenantPortal from './pages/TenantPortal.jsx';
import Shell from './components/Shell.jsx';
import Toast from './components/Toast.jsx';
import ModalHost from './components/ModalHost.jsx';
import Dashboard from './pages/Dashboard.jsx';
import Properties from './pages/Properties.jsx';
import Units from './pages/Units.jsx';
import Tenants from './pages/Tenants.jsx';
import Leases from './pages/Leases.jsx';
import Payments from './pages/Payments.jsx';
import Charges from './pages/Charges.jsx';
import Maintenance from './pages/Maintenance.jsx';
import Reports from './pages/Reports.jsx';

const PAGES = {
  dashboard: Dashboard,
  properties: Properties,
  units: Units,
  tenants: Tenants,
  leases: Leases,
  payments: Payments,
  charges: Charges,
  maintenance: Maintenance,
  reports: Reports
};

// The current page comes from the URL hash, so back/forward and bookmarks work.
function usePage() {
  const read = () => {
    const requested = window.location.hash.slice(1);
    return PAGES[requested] ? requested : 'dashboard';
  };
  const [page, setPage] = useState(read);
  useEffect(() => {
    const onChange = () => setPage(read());
    window.addEventListener('hashchange', onChange);
    return () => window.removeEventListener('hashchange', onChange);
  }, []);
  return page;
}

export default function App() {
  const { token, role, toastState } = useApp();
  const page = usePage();

  // Moving between the welcome page and sign-in changes the hash without changing the page
  // name, so re-render on every hash change.
  const [, setHashVersion] = useState(0);
  useEffect(() => {
    const onHash = () => setHashVersion(v => v + 1);
    window.addEventListener('hashchange', onHash);
    return () => window.removeEventListener('hashchange', onHash);
  }, []);

  useEffect(() => {
    document.title = `RentFlow · ${PAGE_TITLES[page]}`;
  }, [page]);

  // Opened from a password reset email. Works whether or not anyone is signed in.
  if (window.location.hash.startsWith('#reset')) return <ResetPasswordPage />;

  if (!token) return window.location.hash === '#signin' ? <AuthPage /> : <LandingPage />;

  // Tenant accounts get their own home screen; landlords get the dashboard.
  if (role === 'TENANT') {
    return (
      <>
        <TenantPortal />
        <Toast toast={toastState} />
      </>
    );
  }

  const Page = PAGES[page];
  return (
    <>
      <Shell page={page}>
        <Page />
      </Shell>
      <ModalHost />
      <Toast toast={toastState} />
    </>
  );
}
