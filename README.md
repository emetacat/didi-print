# didi-print

Monorepo that houses both the Spring Boot backend and the Vite-based frontend
for the Didi Print service.

## Directory layout

- `backend/` - full backend project (Maven, Spring Boot, Dockerfile, uploads)
- `frontend/` - Vite workspace that builds the public and admin SPAs

## Backend quick start

```bash
cd backend
mvn clean package -DskipTests
java -jar target/didi-print-backend.jar
```

See `backend/README.md` for Docker instructions and additional details.

## Frontend quick start

```bash
cd frontend
pnpm install
pnpm dev
```

The frontend README (`frontend/README.md`) describes the available build
targets (`dist`, `dist-public`, `dist-admin`).
