# Didi Print Frontend (Vue + Vite)

This folder contains the desktop-first administration interface for Didi Print. The stack is Vue 3, Vite, Pinia, Vue Router, Axios, and plain JavaScript (no TypeScript). Layouts are optimised for Windows desktop use and remain responsive for tablets and Android packaging.

## Prerequisites

- Node.js 18 or newer (LTS recommended)
- npm 8 or newer (swap commands if you prefer pnpm/yarn)

Install dependencies:

```bash
cd frontend
npm install
```

If the current machine cannot reach the public registry, perform the install on a connected machine and copy the resulting `node_modules`, or configure an internal mirror.

## Development and build

Start the dev server:

```bash
npm run dev
```

The server listens on port `5173`. `vite.config.js` already proxies `/api` to `http://localhost:8080`. Override the API base through an environment file when needed, for example:

```bash
# .env.development
VITE_API_BASE_URL=http://localhost:8080/api
```

Create a production build:

```bash
npm run build
```

Build artefacts are generated under `frontend/dist`. Use `npm run preview` to serve the production build locally.

## Project layout

- `src/App.vue` – application shell (header, sidebar, main content)
- `src/router/index.js` – routes for dashboard, orders, printers, owners, dormitories, 404
- `src/services/` – Axios client and resource-specific helpers that unwrap the backend `R` responses
- `src/components/` – reusable UI blocks (data table, pagination bar, modal, stats cards, order summary)
- `src/views/` – feature screens wired to the backend (CRUD for printers/owners/dormitories, order lookup)

## API configuration

All requests are routed through `src/services/httpClient.js`. The default base URL is `/api`, so the browser dev server proxy will forward to the backend. In production deployments set `VITE_API_BASE_URL` to the full backend origin and path (for example `https://example.com/api`).

File downloads rely on `buildOrderFileUrl(orderId)` which reuses the configured base URL, so no hard-coded hosts leak into the UI.

## Packaging guidance

### Windows desktop (EXE)

1. **Tauri (recommended)** – small footprint, quick startup. Point Tauri to the Vite `dist` directory, configure icons, and (optionally) enable updater support.
2. **Electron / Electron Forge** – pick when Node native modules or mature ecosystem support is required. Load the `dist` folder inside a `BrowserWindow` and bundle with `electron-builder` or Forge.
3. Remember to set the production API URL before building. Consider storing downloaded order files in a writable app data directory to support offline access or reprints.

### Android (APK)

1. **Capacitor (recommended)** – modern tooling, first-party Android support. Run `npx cap add android`, copy the Vite `dist` output into the Capacitor `www` directory, then build with Android Studio.
2. **Cordova** – viable if your team already relies on Cordova plugins.
3. **Progressive Web App** – add a manifest and service worker to deliver offline access, then instruct users to “install” from Chrome. This is also a good base before wrapping with Capacitor.
4. On Android, prefer HTTPS endpoints and handle large file downloads with resume-friendly APIs or dedicated plugins.

## Future enhancements

- When the backend exposes an order list endpoint, extend `OrdersView.vue` to display paginated results instead of ID-only lookup.
- Integrate authentication once JWT login is available; `src/stores/sessionStore.js` already centralises token handling.
- Add real-time order updates with WebSocket or Server-Sent Events to push acceptance notifications to desktop users.
- Prepare branded assets (icons, splash screens) for desktop and Android packages to deliver a consistent look and feel.

Automation tip:

```bash
# Example script to build the web app then package via Tauri/Electron/Capacitor
npm run build && npm run tauri build
```

Remove or replace the final command with the toolchain you adopt.*** End Patch
