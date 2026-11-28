# RentFlow frontend (React)

This folder is the new React frontend. Its production build is written into
`../src/main/resources/static`, so Spring Boot serves it from the same address as the API.

## First-time setup

Requires Node.js 18 or newer.

    cd frontend
    npm install

## Development

Start the Spring Boot backend on port 8080, then in another terminal:

    cd frontend
    npm run dev

Open the address Vite prints (usually http://localhost:5173). API calls are proxied to port 8080.

## Production build

    cd frontend
    npm run build

This replaces the contents of `src/main/resources/static`. Back up the old vanilla files first
if you still need them. After the build, run the Spring Boot app and open http://localhost:8080.

## What is in place

- Landlord: sign in, create account, first-time profile setup, dashboard, properties, units,
  tenants, leases, payments, rent charges, maintenance, reports, maintenance links, and tenant messages.
- Tenant: sign in, register, and a home screen with the property, lease end date, outstanding
  balance, recent payments, and M-Pesa Paybill instructions with a "I've paid" form.

## Endpoints the tenant screens need

These do not exist on the backend yet. The screens will show an error until they are added:

| Method | Path | Purpose |
|---|---|---|
| POST | `/auth/tenant/login` | Body `{ identifier, password }`, returns a JWT with `"role": "TENANT"` |
| POST | `/auth/tenant/register` | Body `{ firstName, lastName, phone, email, nationalId, password }` |
| GET | `/api/tenant/me` | `{ name, property, unit, leaseEnds, outstanding, paybill, accountNumber }` |
| GET | `/api/tenant/payments` | Payments for the signed-in tenant |
| POST | `/api/tenant/payment-claims` | Body `{ amount, mpesaCode }`. The landlord confirms the claim |

The landlord app reads the role from the JWT `role` claim. Accounts without a role claim are treated as landlords.
