# Telegram Shop · Admin Dashboard

A Vue 3 + Vite admin for the Telegram Shop backend. Manage categories and
products (with image upload), and view/update orders. Consumes the shop's REST
API — the same API the bot uses.

## Stack

Vue 3.5 · Vite 6 · Vue Router 4 · Pinia · Axios · Tailwind CSS 3

## Run (dev)

The backend must be running on `http://localhost:8091` (see `../backend`).

```bash
npm install
npm run dev        # http://localhost:5174
```

Vite proxies `/api/*` to the backend, so there are no CORS issues in dev.
Point it elsewhere with `VITE_API_PROXY_TARGET`:

```bash
VITE_API_PROXY_TARGET=http://192.168.1.50:8091 npm run dev
```

## Build

```bash
npm run build      # outputs dist/
npm run preview
```

## Structure

```
src/
├── api/         http.js (envelope unwrap) + categories/products/orders
├── components/  BaseModal, ToastHost
├── composables/ useToast
├── layouts/     AppLayout (sidebar)
├── router/      routes
└── views/       Dashboard, Categories, Products, Orders
```

## Features

- **Categories** — list, create, edit, soft-delete.
- **Products** — per-category list, create/edit/delete, **upload/remove image**
  (multipart → stored base64 in the DB), thumbnail preview.
- **Orders** — paginated list, detail with line items, status updates
  (PENDING → CONFIRMED → PAID → FULFILLED / CANCELLED).
- **Dashboard** — counts + recent orders.

## Notes

- The shop backend currently has **no auth**, so the dashboard sends no token.
  When you add security to the API, add a login + bearer-token interceptor in
  `src/api/http.js` (the ERP dashboard's `http.js` is a ready reference).
