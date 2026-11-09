# ZipLink – URL Shortener

Spring Boot 3 + PostgreSQL backend with a React (Vite) frontend.

## Prerequisites

- Java 21
- Node.js 18+
- PostgreSQL 16 (or Docker)

## 1. Start PostgreSQL

With Docker:

```bash
docker run -d --name ziplink-db -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=ziplink -p 5432:5432 postgres:16
```

Or with a local install: `createdb ziplink` (user/password `postgres`/`postgres`, see `application.properties`).

## 2. Run the backend

```bash
./mvnw spring-boot:run
```

Runs on http://localhost:8080. Tables are created automatically.

## 3. Run the frontend

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173.

## Test

Unit tests (no database needed):

```bash
./mvnw test
```

Manual API check:

```bash
curl -X POST localhost:8080/api/urls -H 'Content-Type: application/json' \
  -d '{"url":"https://example.com","customAlias":"demo","expiresInDays":7}'
curl -i localhost:8080/demo
curl localhost:8080/api/urls
```

## API

| Method | Path | Description |
|---|---|---|
| POST | `/api/urls` | Create short URL |
| GET | `/{code}` | 302 redirect |
| GET | `/api/urls` | List all URLs |
| GET | `/api/urls/{code}` | Stats for one URL |
| DELETE | `/api/urls/{code}` | Delete URL |
