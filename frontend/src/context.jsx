import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { Api, TOKEN_KEY, setUnauthorizedHandler } from './api.js';
import { usernameFromToken, roleFromToken } from './format.js';
import { SAMPLE_DATA } from './sampleData.js';

const AppContext = createContext(null);

const EMPTY_DATA = {
  properties: [],
  units: [],
  tenants: [],
  leases: [],
  paymentsByProperty: {},
  charges: [],
  maintenance: []
};

// Loads everything the screens need, in the same order the vanilla app used.
async function loadAllData() {
  const properties = await Api.properties();

  const [unitLists, paymentLists, tenants, leases, maintenance] = await Promise.all([
    Promise.all(properties.map(p => Api.units(p.id))),
    Promise.all(properties.map(p => Api.paymentsForProperty(p.id))),
    Api.tenants(),
    Api.leases(),
    Api.maintenance()
  ]);

  const chargeLists = await Promise.all(leases.map(l => Api.chargesForLease(l.id)));

  return {
    properties,
    units: unitLists.flat(),
    paymentsByProperty: Object.fromEntries(properties.map((p, i) => [p.id, paymentLists[i]])),
    tenants: tenants.map(t => ({
      id: t.id,
      name: t.name,
      phone: t.phone,
      email: t.email || '',
      status: t.status
    })),
    leases,
    maintenance,
    charges: chargeLists.flat()
  };
}

export function AppProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem(TOKEN_KEY));
  const [data, setData] = useState(EMPTY_DATA);
  const [needsSetup, setNeedsSetup] = useState(false);
  // Preview mode: sample data, no server calls. Only offered in "npm run dev".
  const [demo, setDemo] = useState(false);
  const [demoRole, setDemoRole] = useState('LANDLORD');
  const [search, setSearch] = useState('');
  const [toastState, setToastState] = useState(null);
  const [modal, setModal] = useState(null); // { kind, ...props }
  // Lease chosen on the Leases page, used to pre-filter Rent charges.
  const [chargeLease, setChargeLease] = useState('');
  const toastTimer = useRef(null);

  const toast = useCallback((message, type = 'success') => {
    setToastState({ message, type, id: Date.now() });
    clearTimeout(toastTimer.current);
    toastTimer.current = setTimeout(() => setToastState(null), type === 'error' ? 7000 : 3000);
  }, []);

  const signOut = useCallback(() => {
    setDemo(false);
    localStorage.removeItem(TOKEN_KEY);
    setToken(null);
    setData(EMPTY_DATA);
    setNeedsSetup(false);
    setModal(null);
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(signOut);
  }, [signOut]);

  const reload = useCallback(async () => {
    if (demo) return;
    try {
      const next = await loadAllData();
      setData(next);
      setNeedsSetup(false);
    } catch (error) {
      // Signed in, but no landlord profile yet.
      if (error.status === 404 && /landlord/i.test(error.message)) {
        setData(EMPTY_DATA);
        setNeedsSetup(true);
        return;
      }
      throw error;
    }
  }, [demo]);

  const role = demo ? demoRole : (token ? roleFromToken(token) : null);

  useEffect(() => {
    if (!token || role === 'TENANT' || demo) return;
    reload().catch(error => toast(error.message, 'error'));
  }, [token, role, demo, reload, toast]);

  // role is 'LANDLORD' or 'TENANT'. Nothing is sent to the server in preview mode.
  const startDemo = useCallback((role = 'LANDLORD') => {
    setData(SAMPLE_DATA);
    setNeedsSetup(false);
    setDemoRole(role);
    setDemo(true);
    setToken('demo');
  }, []);

  // Stores a token from either sign-in form. The role in the token decides which app opens.
  const setSession = useCallback(newToken => {
    localStorage.setItem(TOKEN_KEY, newToken);
    setToken(newToken);
  }, []);

  const login = useCallback(async (username, password) => {
    setSession(await Api.login(username, password));
  }, [setSession]);

  const openModal = useCallback(config => setModal(config), []);
  const closeModal = useCallback(() => setModal(null), []);

  const value = useMemo(() => ({
    token,
    role,
    username: token ? usernameFromToken(token) : '',
    setSession,
    data,
    needsSetup,
    reload,
    login,
    signOut,
    toast,
    toastState,
    search,
    setSearch,
    modal,
    openModal,
    closeModal,
    chargeLease,
    setChargeLease,
    demo,
    startDemo
  }), [token, role, setSession, data, needsSetup, reload, login, signOut, toast, toastState, search, modal, openModal, closeModal, chargeLease, demo, startDemo]);

  return <AppContext.Provider value={value}>{children}</AppContext.Provider>;
}

export function useApp() {
  const context = useContext(AppContext);
  if (!context) throw new Error('useApp must be used inside AppProvider');
  return context;
}
