import { Building2, KeyRound, Wallet, Smartphone, Wrench, Bell, Camera, CheckCircle2 } from 'lucide-react';
import Brand from '../components/Brand.jsx';

const FEATURES = [
  { icon: Building2, title: 'Properties and units', text: 'Keep every building and unit in one place, with its occupancy and a photo for each property.' },
  { icon: KeyRound, title: 'Leases', text: 'Record who lives where, on what terms, and when each lease starts and ends.' },
  { icon: Wallet, title: 'Rent and payments', text: 'Rent charges are added to each lease. Payments are recorded against them, so balances stay current.' },
  { icon: Smartphone, title: 'M-Pesa payments', text: 'Tenants pay through the M-Pesa Paybill and report their code. The landlord confirms each payment before it counts.' },
  { icon: Wrench, title: 'Maintenance', text: 'Tenants report problems from their own dashboard and follow each request until it is resolved.' },
  { icon: Bell, title: 'Notifications', text: 'Tenants are told about new charges, payments, overdue rent and maintenance updates by SMS or email.' }
];

const LANDLORD_POINTS = [
  'Add your properties, with a photo for each one',
  'Register tenants and create leases',
  'Track rent due, payments received and open balances',
  'Confirm tenant payment reports and manage maintenance requests',
  'See delivery status for every message sent to a tenant'
];

const TENANT_POINTS = [
  'Sign in with your phone number or email',
  'See your property, lease end date and outstanding balance',
  'Find the Paybill details and report a payment',
  'Report a problem and follow its progress',
  'Review your payments and requests at any time'
];

export default function LandingPage() {
  return (
    <div className="min-h-screen bg-white text-navy-900">
      <header className="sticky top-0 z-10 border-b border-navy-100 bg-white/90 backdrop-blur">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
          <Brand />
          <a href="#signin" className="rounded-xl bg-brand-500 px-5 py-2.5 text-sm font-semibold text-white shadow-sm shadow-brand-500/30 hover:bg-brand-600">
            Sign in
          </a>
        </div>
      </header>

      <section className="relative overflow-hidden bg-gradient-to-br from-navy-800 via-navy-900 to-[#0a1a2e] text-white">
        <div className="absolute -left-24 bottom-0 h-96 w-96 rounded-full bg-brand-500/25 blur-3xl" />
        <div className="absolute -right-20 top-0 h-80 w-80 rounded-full bg-sky-400/10 blur-3xl" />
        <div className="relative mx-auto max-w-6xl px-6 py-20 md:py-28">
          <span className="inline-block rounded-full border border-brand-400/30 bg-brand-500/10 px-3 py-1 text-xs font-semibold uppercase tracking-widest text-brand-200">
            Property management
          </span>
          <h1 className="mt-6 max-w-3xl text-4xl font-extrabold leading-tight tracking-tight md:text-5xl">
            Rent collection and property management, <span className="text-brand-400">in one place.</span>
          </h1>
          <p className="mt-6 max-w-2xl text-lg text-navy-100">
            RentFlow helps landlords run their properties and helps tenants keep up with rent and repairs.
            Landlords manage buildings, leases and payments. Tenants see their own home, pay rent and report problems, all from one account.
          </p>
          <div className="mt-10 flex flex-wrap gap-4">
            <a href="#signin" className="rounded-xl bg-brand-500 px-6 py-3 text-base font-semibold text-white shadow-lg shadow-brand-500/30 hover:bg-brand-600">
              Sign in
            </a>
            <a href="#signin" className="rounded-xl border border-white/20 px-6 py-3 text-base font-semibold text-white hover:bg-white/10">
              Create an account
            </a>
          </div>
        </div>
      </section>

      <section className="mx-auto max-w-6xl px-6 py-20">
        <div className="max-w-2xl">
          <h2 className="text-3xl font-bold tracking-tight">Everything you need to run your rentals</h2>
          <p className="mt-3 text-navy-500">From the first lease to the last payment, the same system keeps landlords and tenants on the same page.</p>
        </div>
        <div className="mt-12 grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {FEATURES.map(({ icon: Icon, title, text }) => (
            <div key={title} className="rounded-2xl border border-navy-100 bg-white p-6 shadow-sm">
              <span className="grid h-11 w-11 place-items-center rounded-xl bg-brand-50 text-brand-600">
                <Icon size={21} strokeWidth={2} />
              </span>
              <h3 className="mt-5 text-lg font-semibold">{title}</h3>
              <p className="mt-2 text-sm leading-relaxed text-navy-500">{text}</p>
            </div>
          ))}
        </div>
      </section>

      <section className="bg-navy-50/60">
        <div className="mx-auto grid max-w-6xl gap-10 px-6 py-20 md:grid-cols-2">
          <div className="rounded-2xl bg-white p-8 shadow-sm ring-1 ring-navy-100">
            <div className="flex items-center gap-3">
              <span className="grid h-10 w-10 place-items-center rounded-xl bg-navy-800 text-white"><Building2 size={19} /></span>
              <h3 className="text-xl font-bold">For landlords</h3>
            </div>
            <ul className="mt-6 space-y-3">
              {LANDLORD_POINTS.map(point => (
                <li key={point} className="flex items-start gap-3 text-navy-600">
                  <CheckCircle2 size={18} className="mt-0.5 shrink-0 text-brand-500" />
                  {point}
                </li>
              ))}
            </ul>
          </div>

          <div className="rounded-2xl bg-white p-8 shadow-sm ring-1 ring-navy-100">
            <div className="flex items-center gap-3">
              <span className="grid h-10 w-10 place-items-center rounded-xl bg-brand-500 text-white"><Camera size={19} /></span>
              <h3 className="text-xl font-bold">For tenants</h3>
            </div>
            <ul className="mt-6 space-y-3">
              {TENANT_POINTS.map(point => (
                <li key={point} className="flex items-start gap-3 text-navy-600">
                  <CheckCircle2 size={18} className="mt-0.5 shrink-0 text-brand-500" />
                  {point}
                </li>
              ))}
            </ul>
          </div>
        </div>
      </section>

      <section className="mx-auto max-w-6xl px-6 py-20 text-center">
        <h2 className="text-3xl font-bold tracking-tight">Ready to get started?</h2>
        <p className="mx-auto mt-3 max-w-xl text-navy-500">Sign in to your account, or create one as a landlord. Tenants sign in with the phone number or email your landlord has on record.</p>
        <a href="#signin" className="mt-8 inline-block rounded-xl bg-brand-500 px-7 py-3.5 text-base font-semibold text-white shadow-lg shadow-brand-500/30 hover:bg-brand-600">
          Go to sign in
        </a>
      </section>

      <footer className="border-t border-navy-100">
        <div className="mx-auto flex max-w-6xl flex-col items-center justify-between gap-4 px-6 py-8 text-sm text-navy-500 md:flex-row">
          <Brand />
          <p>Forgot your password? Use the link on the sign-in page.</p>
          <a href="#signin" className="font-semibold text-brand-600 hover:underline">Sign in</a>
        </div>
      </footer>
    </div>
  );
}
