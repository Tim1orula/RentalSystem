import { useState } from 'react';
import { Eye, EyeOff, Lock, Mail, Phone, User, IdCard, Building2, CheckCircle2, MessageSquare, Wallet, Wrench } from 'lucide-react';
import { Api } from '../api.js';
import { useApp } from '../context.jsx';
import Brand from '../components/Brand.jsx';

const INPUT = 'w-full rounded-xl border border-navy-100 bg-white py-3 pl-11 pr-4 text-sm text-navy-900 placeholder:text-navy-300';

function Field({ icon: Icon, label, ...props }) {
  return (
    <label className="block text-sm font-medium text-navy-700">
      <span className="mb-1.5 block">{label}</span>
      <span className="relative block">
        <Icon size={18} className="pointer-events-none absolute left-3.5 top-1/2 -translate-y-1/2 text-navy-300" />
        <input className={INPUT} {...props} />
      </span>
    </label>
  );
}

function PasswordField({ label = 'Password', ...props }) {
  const [shown, setShown] = useState(false);
  return (
    <label className="block text-sm font-medium text-navy-700">
      <span className="mb-1.5 block">{label}</span>
      <span className="relative block">
        <Lock size={18} className="pointer-events-none absolute left-3.5 top-1/2 -translate-y-1/2 text-navy-300" />
        <input type={shown ? 'text' : 'password'} className={`${INPUT} pr-11`} {...props} />
        <button type="button" onClick={() => setShown(s => !s)} className="absolute right-3 top-1/2 -translate-y-1/2 text-navy-300 hover:text-navy-600" aria-label={shown ? 'Hide password' : 'Show password'}>
          {shown ? <EyeOff size={18} /> : <Eye size={18} />}
        </button>
      </span>
    </label>
  );
}

function Segmented({ value, onChange, options }) {
  return (
    <div className="inline-flex rounded-2xl bg-navy-50 p-1">
      {options.map(o => (
        <button key={o.value} type="button" onClick={() => onChange(o.value)}
          className={`flex items-center gap-2 rounded-xl px-5 py-2.5 text-sm font-semibold transition ${value === o.value ? 'bg-white text-navy-900 shadow-sm' : 'text-navy-500 hover:text-navy-800'}`}>
          <o.icon size={16} /> {o.label}
        </button>
      ))}
    </div>
  );
}

// Left side of the sign-in screen: brand, illustration and the main features.
function HeroPanel() {
  return (
    <div className="relative hidden overflow-hidden bg-gradient-to-br from-navy-800 via-navy-900 to-[#0a1a2e] p-12 text-white lg:flex lg:flex-col lg:justify-between">
      <div className="absolute -left-24 bottom-0 h-96 w-96 rounded-full bg-brand-500/25 blur-3xl" />
      <div className="absolute -right-20 top-10 h-80 w-80 rounded-full bg-sky-400/10 blur-3xl" />

      <div className="relative"><Brand tone="dark" size="lg" /></div>

      <div className="relative flex flex-1 items-center justify-center py-10">
        {/* Illustrated building: stands in for property photography. */}
        <svg viewBox="0 0 420 300" className="w-full max-w-md drop-shadow-2xl" aria-hidden="true">
          <rect x="60" y="70" width="250" height="210" rx="6" fill="#1e3a64" />
          <rect x="300" y="120" width="90" height="160" rx="6" fill="#16305a" />
          <path d="M60 70 L185 20 L310 70 Z" fill="#f97316" />
          {[0, 1, 2, 3].map(row => [0, 1, 2].map(col => (
            <rect key={`${row}-${col}`} x={84 + col * 74} y={100 + row * 44} width="44" height="28" rx="3"
              fill={(row + col) % 3 === 0 ? '#fbbf24' : '#3b5f94'} opacity={(row + col) % 3 === 0 ? 0.95 : 0.9} />
          )))}
          <rect x="165" y="222" width="50" height="58" rx="3" fill="#0b1a33" />
          {[0, 1].map(col => (
            <rect key={`b${col}`} x={318 + col * 34} y={148} width="22" height="22" rx="3" fill="#fbbf24" opacity="0.85" />
          ))}
          <rect x="30" y="278" width="360" height="6" rx="3" fill="#24406e" />
        </svg>
      </div>

      <div className="relative">
        <h2 className="text-4xl font-extrabold tracking-tight">Rent Smart.<br /><span className="text-brand-400">Live Better.</span></h2>
        <ul className="mt-7 space-y-3 text-navy-100">
          {['Manage your properties and units', 'Track rent payments and balances', 'Keep tenants informed by SMS and email'].map(t => (
            <li key={t} className="flex items-center gap-3">
              <span className="grid h-6 w-6 place-items-center rounded-full bg-brand-500"><CheckCircle2 size={15} /></span>
              {t}
            </li>
          ))}
        </ul>
        <div className="mt-8 flex gap-6 text-xs text-navy-300">
          <span className="flex items-center gap-2"><Building2 size={15} /> Properties</span>
          <span className="flex items-center gap-2"><Wallet size={15} /> Payments</span>
          <span className="flex items-center gap-2"><Wrench size={15} /> Maintenance</span>
          <span className="flex items-center gap-2"><MessageSquare size={15} /> Alerts</span>
        </div>
      </div>
    </div>
  );
}

function LandlordLogin({ onRegister, onForgot }) {
  const { login } = useApp();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function submit(event) {
    event.preventDefault();
    const form = Object.fromEntries(new FormData(event.target));
    setError('');
    setBusy(true);
    try {
      await login(form.username.trim(), form.password);
    } catch (err) {
      setError(err.status === 401 || err.status === 403 ? 'Incorrect username or password.' : err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <form onSubmit={submit} className="space-y-5">
      <Field icon={User} label="Username" name="username" required autoComplete="username" placeholder="Your username" />
      <PasswordField name="password" required autoComplete="current-password" placeholder="••••••••" />
      <div className="-mt-2 text-right"><button type="button" onClick={onForgot} className="text-sm font-semibold text-brand-600 hover:underline">Forgot password?</button></div>
      {error && <p className="rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700 ring-1 ring-rose-200">{error}</p>}
      <button type="submit" disabled={busy}
        className="h-12 w-full rounded-xl bg-brand-500 text-base font-semibold text-white shadow-lg shadow-brand-500/30 transition hover:bg-brand-600 disabled:opacity-60">
        {busy ? 'Signing in…' : 'Sign in'}
      </button>
      <p className="text-center text-sm text-navy-500">
        New landlord? <button type="button" onClick={onRegister} className="font-semibold text-brand-600 hover:underline">Create an account</button>
      </p>
    </form>
  );
}

function LandlordRegister({ onDone }) {
  const { toast } = useApp();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function submit(event) {
    event.preventDefault();
    const form = Object.fromEntries(new FormData(event.target));
    setError('');
    setBusy(true);
    try {
      await Api.register({
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        username: form.username.trim(),
        email: form.email.trim(),
        phone: form.phone.trim(),
        password: form.password
      });
      toast('Account created. Sign in to continue.');
      onDone(form.username.trim());
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <form onSubmit={submit} className="space-y-4">
      <div className="grid gap-4 sm:grid-cols-2">
        <Field icon={User} label="First name" name="firstName" required />
        <Field icon={User} label="Last name" name="lastName" required />
      </div>
      <Field icon={User} label="Username" name="username" required autoComplete="username" />
      <Field icon={Mail} label="Email" name="email" type="email" required />
      <Field icon={Phone} label="Phone" name="phone" required />
      <PasswordField name="password" minLength={8} required autoComplete="new-password" label="Password (at least 8 characters)" />
      {error && <p className="rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700 ring-1 ring-rose-200">{error}</p>}
      <button type="submit" disabled={busy}
        className="h-12 w-full rounded-xl bg-navy-800 text-base font-semibold text-white transition hover:bg-navy-700 disabled:opacity-60">
        {busy ? 'Creating account…' : 'Create account'}
      </button>
      <p className="text-center text-sm text-navy-500">
        Already registered? <button type="button" onClick={() => onDone('')} className="font-semibold text-brand-600 hover:underline">Sign in</button>
      </p>
    </form>
  );
}

function TenantLogin({ onRegister, onForgot }) {
  const { setSession } = useApp();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function submit(event) {
    event.preventDefault();
    const form = Object.fromEntries(new FormData(event.target));
    setError('');
    setBusy(true);
    try {
      setSession(await Api.tenantLogin(form.identifier.trim(), form.password));
    } catch (err) {
      setError(err.status === 401 || err.status === 403 ? 'Incorrect phone/email or password.' : err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <form onSubmit={submit} className="space-y-5">
      <Field icon={Mail} label="Phone or email" name="identifier" required autoComplete="username" placeholder="0712 345 678 or you@example.com" />
      <PasswordField name="password" required autoComplete="current-password" />
      <div className="-mt-2 text-right"><button type="button" onClick={onForgot} className="text-sm font-semibold text-brand-600 hover:underline">Forgot password?</button></div>
      {error && <p className="rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700 ring-1 ring-rose-200">{error}</p>}
      <button type="submit" disabled={busy}
        className="h-12 w-full rounded-xl bg-brand-500 text-base font-semibold text-white shadow-lg shadow-brand-500/30 transition hover:bg-brand-600 disabled:opacity-60">
        {busy ? 'Signing in…' : 'Sign in'}
      </button>
      <p className="text-center text-sm text-navy-500">
        No account yet? <button type="button" onClick={onRegister} className="font-semibold text-brand-600 hover:underline">Register as a tenant</button>
      </p>
    </form>
  );
}

function TenantRegister({ onDone }) {
  const { toast } = useApp();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function submit(event) {
    event.preventDefault();
    const form = Object.fromEntries(new FormData(event.target));
    setError('');
    setBusy(true);
    try {
      await Api.tenantRegister({
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        phone: form.phone.trim(),
        email: form.email.trim(),
        nationalId: form.nationalId.trim(),
        password: form.password
      });
      toast('Account created. Sign in to continue.');
      onDone();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <form onSubmit={submit} className="space-y-4">
      <div className="grid gap-4 sm:grid-cols-2">
        <Field icon={User} label="First name" name="firstName" required />
        <Field icon={User} label="Last name" name="lastName" required />
      </div>
      <Field icon={Phone} label="Phone" name="phone" required placeholder="0712 345 678" />
      <Field icon={Mail} label="Email" name="email" type="email" required />
      <Field icon={IdCard} label="National ID" name="nationalId" required />
      <PasswordField name="password" minLength={8} required autoComplete="new-password" label="Password (at least 8 characters)" />
      {error && <p className="rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700 ring-1 ring-rose-200">{error}</p>}
      <button type="submit" disabled={busy}
        className="h-12 w-full rounded-xl bg-navy-800 text-base font-semibold text-white transition hover:bg-navy-700 disabled:opacity-60">
        {busy ? 'Creating account…' : 'Create tenant account'}
      </button>
      <p className="text-center text-sm text-navy-500">
        Already registered? <button type="button" onClick={onDone} className="font-semibold text-brand-600 hover:underline">Sign in</button>
      </p>
    </form>
  );
}

// Asks for an email link. Landlords use an email or username, tenants a phone or email.
function ForgotPassword({ accountType, onBack }) {
  const [busy, setBusy] = useState(false);
  const [sent, setSent] = useState(false);
  const [error, setError] = useState('');
  const tenant = accountType === 'TENANT';

  async function submit(event) {
    event.preventDefault();
    const form = Object.fromEntries(new FormData(event.target));
    setError('');
    setBusy(true);
    try {
      await Api.forgotPassword(accountType, form.identifier.trim());
      setSent(true);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  if (sent) {
    return (
      <div className="space-y-6 text-center">
        <p className="rounded-xl bg-emerald-50 px-4 py-4 text-sm text-emerald-800 ring-1 ring-emerald-200">
          If an account matches those details, we've sent a reset link to its email address. The link expires in 30 minutes.
        </p>
        <button type="button" onClick={onBack} className="text-sm font-semibold text-brand-600 hover:underline">Back to sign in</button>
      </div>
    );
  }

  return (
    <form onSubmit={submit} className="space-y-5">
      <Field icon={Mail} label={tenant ? 'Phone or email' : 'Email or username'} name="identifier" required autoComplete="username" />
      {error && <p className="rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700 ring-1 ring-rose-200">{error}</p>}
      <button type="submit" disabled={busy}
        className="h-12 w-full rounded-xl bg-brand-500 text-base font-semibold text-white shadow-lg shadow-brand-500/30 transition hover:bg-brand-600 disabled:opacity-60">
        {busy ? 'Sending…' : 'Send reset link'}
      </button>
      <p className="text-center text-sm text-navy-500">
        <button type="button" onClick={onBack} className="font-semibold text-brand-600 hover:underline">Back to sign in</button>
      </p>
    </form>
  );
}

// Opened from the email link: #reset?type=tenant&token=...
export function ResetPasswordPage() {
  const params = new URLSearchParams(window.location.hash.split('?')[1] || '');
  const token = params.get('token') || '';
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [busy, setBusy] = useState(false);
  const [done, setDone] = useState(false);
  const [error, setError] = useState('');

  async function submit(event) {
    event.preventDefault();
    setError('');
    if (password !== confirm) {
      setError('The two passwords do not match.');
      return;
    }
    setBusy(true);
    try {
      await Api.resetPassword(token, password);
      setDone(true);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  const input = 'w-full rounded-xl border border-navy-100 px-4 py-3 text-sm text-navy-900';

  return (
    <div className="grid min-h-screen place-items-center bg-navy-50 px-6 py-12">
      <div className="w-full max-w-md rounded-2xl bg-white p-8 shadow-sm ring-1 ring-navy-100">
        <div className="mb-6"><Brand /></div>
        <h1 className="text-2xl font-extrabold tracking-tight text-navy-900">Choose a new password</h1>

        {done ? (
          <div className="mt-6 space-y-4">
            <p className="rounded-xl bg-emerald-50 px-4 py-3 text-sm text-emerald-800 ring-1 ring-emerald-200">
              Your password has been changed. You can sign in now.
            </p>
            <a href="/" className="block h-12 w-full rounded-xl bg-brand-500 text-center text-base font-semibold leading-[3rem] text-white">
              Go to sign in
            </a>
          </div>
        ) : (
          <form onSubmit={submit} className="mt-6 space-y-5">
            {!token && (
              <p className="rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700 ring-1 ring-rose-200">
                This link is incomplete. Request a new reset link from the sign-in page.
              </p>
            )}
            <label className="block text-sm font-medium text-navy-700">
              <span className="mb-1.5 block">New password (at least 8 characters)</span>
              <input type="password" required minLength={8} value={password} onChange={e => setPassword(e.target.value)} className={input} />
            </label>
            <label className="block text-sm font-medium text-navy-700">
              <span className="mb-1.5 block">Confirm new password</span>
              <input type="password" required minLength={8} value={confirm} onChange={e => setConfirm(e.target.value)} className={input} />
            </label>
            {error && <p className="rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700 ring-1 ring-rose-200">{error}</p>}
            <button type="submit" disabled={busy || !token}
              className="h-12 w-full rounded-xl bg-brand-500 text-base font-semibold text-white shadow-lg shadow-brand-500/30 transition hover:bg-brand-600 disabled:opacity-60">
              {busy ? 'Saving…' : 'Save new password'}
            </button>
          </form>
        )}
      </div>
    </div>
  );
}

export default function AuthPage() {
  const { startDemo } = useApp();
  const [audience, setAudience] = useState('landlord');
  const [mode, setMode] = useState('login');

  const heading = mode === 'login' ? 'Welcome Back' : audience === 'landlord' ? 'Create your account' : 'Join RentFlow';
  const subheading = mode === 'login'
    ? `Sign in to your RentFlow ${audience} account`
    : audience === 'landlord' ? 'Start managing your properties in minutes' : 'Create an account to see your home and pay rent';
  const accountType = audience === 'landlord' ? 'LANDLORD' : 'TENANT';

  return (
    <div className="grid min-h-screen lg:grid-cols-2">
      <HeroPanel />

      <div className="flex items-center justify-center bg-white px-6 py-12">
        <div className="w-full max-w-md">
          <div className="mb-8 lg:hidden"><Brand /></div>

          <a href="#" className="mb-6 inline-block text-sm font-semibold text-brand-600 hover:underline">← Back to home</a>

          <div className="mb-8 flex justify-center">
            <Segmented value={audience} onChange={v => { setAudience(v); setMode('login'); }}
              options={[{ value: 'landlord', label: 'Landlord', icon: Building2 }, { value: 'tenant', label: 'Tenant', icon: User }]} />
          </div>

          {mode === 'forgot' ? (
            <>
              <h1 className="text-center text-3xl font-extrabold tracking-tight text-navy-900">Reset your password</h1>
              <p className="mt-2 text-center text-sm text-navy-500">We'll email you a link to choose a new one.</p>
              <div className="mt-8">
                <ForgotPassword accountType={accountType} onBack={() => setMode('login')} />
              </div>
            </>
          ) : (
            <>
              <h1 className="text-center text-3xl font-extrabold tracking-tight text-navy-900">{heading}</h1>
              <p className="mt-2 text-center text-sm text-navy-500">{subheading}</p>

              <div className="mt-8">
                {audience === 'landlord' && mode === 'login' && <LandlordLogin onRegister={() => setMode('register')} onForgot={() => setMode('forgot')} />}
                {audience === 'landlord' && mode === 'register' && <LandlordRegister onDone={() => setMode('login')} />}
                {audience === 'tenant' && mode === 'login' && <TenantLogin onRegister={() => setMode('register')} onForgot={() => setMode('forgot')} />}
                {audience === 'tenant' && mode === 'register' && <TenantRegister onDone={() => setMode('login')} />}
              </div>
            </>
          )}

          {import.meta.env.DEV && (
            <div className="mt-10 rounded-2xl border border-dashed border-navy-300 p-4 text-center">
              <p className="mb-3 text-xs text-navy-500">Development preview. Uses sample data. Saving changes needs the backend.</p>
              <div className="flex flex-col gap-2">
                <button type="button" onClick={() => startDemo('LANDLORD')} className="text-sm font-semibold text-brand-600 hover:underline">
                  Preview the landlord app
                </button>
                <button type="button" onClick={() => startDemo('TENANT')} className="text-sm font-semibold text-brand-600 hover:underline">
                  Preview the tenant app
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
