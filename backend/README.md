# Didi Print Backend

Spring Boot + MyBatis-Plus backend skeleton for the "Didi Print" campus printing service.

## How to run

1. Configure your database (create database `didi_print`) and set environment variables:
   - `DB_HOST`, `DB_USER`, `DB_PASS`
2. Build backend:
   ```bash
   mvn clean package -DskipTests
   ```
3. Run backend:
   ```bash
   java -jar target/didi-print-backend.jar
   ```

Or using Docker:

```bash
docker build -t didi-print-backend .
docker run -d -p 8080:8080 --env-file .env didi-print-backend
```

## Frontend (Vue + Vite)

The customer/owner site and the admin console now live in the sibling directory
`../frontend/` and build as two separate bundles there.

### Install dependencies

```bash
cd ../frontend
pnpm install
```

### Development

- Customer site: `pnpm dev` (serves `index.html`)
- Admin site: `pnpm run dev:admin` (serves `admin.html` on port 5174)

Both share the same codebase and use history mode routing.

### Production builds

| Target | Command | Output folder | Purpose |
| --- | --- | --- | --- |
| Public | `BUILD_TARGET=public pnpm build` | `dist-public` | Customer landing + owner self-service |
| Admin | `BUILD_TARGET=admin pnpm build` | `dist-admin` | Admin console (login + dashboard) |
| Both (combined deploy) | `pnpm build` | `dist` | Useful for quick smoke-tests only |

> Windows PowerShell: `$env:BUILD_TARGET='public'; pnpm build`

## Recommended hosting topology

- Customer/owner SPA -> `https://print.didiprint.com` (deploy `dist-public`)
- Admin SPA -> `https://admin.didiprint.com` (deploy `dist-admin`)

Configure your HTTP server (nginx, Caddy, etc.) so that unknown routes fall back to their respective `index.html` / `admin.html`.

Backend `application.yml` already ships with:

```yaml
app:
  web:
    public-origin: https://print.didiprint.com
    admin-origin: https://admin.didiprint.com
```

If you use different hostnames, update the values accordingly or set them via environment variables.
