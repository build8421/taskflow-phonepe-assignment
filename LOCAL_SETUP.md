# Local Development Setup (Without Docker)

---

## 1. PostgreSQL Setup

Install PostgreSQL 16:
```bash
brew install postgresql@16
brew services start postgresql@16
```

Create DB and user:
```bash
psql postgres
```

```sql
CREATE USER taskflow WITH PASSWORD 'taskflow_secret';
CREATE DATABASE taskflow OWNER taskflow;
\q
```

Verify connection:
```bash
psql -U taskflow -d taskflow
```

---

## 2. Environment Variables

Single `.env` at repo root — used by both local dev and Docker Compose:

```bash
# From repo root
cp .env.example .env
```

Edit `.env` — set `DB_HOST=localhost` for local dev:
```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=taskflow
DB_USER=taskflow
DB_PASSWORD=taskflow_secret
JWT_SECRET=supersecretkey1234567890abcdefghij
SERVER_PORT=8080
```

> `JWT_SECRET` must be at least 32 characters.

---

## 3. Run Backend

```bash
cd backend
./mvnw spring-boot:run
```

- API available at: http://localhost:8080
- Flyway migrations run automatically on startup
- Seed data created on first run (`test@example.com` / `password123`)

---

## 4. Run Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend available at: http://localhost:3000

---

## 5. Testing

### Postman
Import `backend/src/test/postman/TaskFlow.postman_collection.json` into Postman.
Run **Login** first — token is saved automatically. Then use any other request.

### curl
```bash
# Login
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"password123"}'

# Copy token from response, then list projects
curl http://localhost:8080/projects \
  -H "Authorization: Bearer <token>"
```

### Browser
Open http://localhost:3000 — login with `test@example.com` / `password123`.
