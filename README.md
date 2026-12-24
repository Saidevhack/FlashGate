# FlashGate

FlashGate is a high-traffic event ticket booking platform built to handle flash-sale demand using a **virtual waiting room**, **atomic Redis seat locking**, **stampede-safe cache hydration**, and **idempotent checkout** — structured with **Hexagonal Architecture (Ports & Adapters)**.

## Features Implemented

- **Stateless Auth & Edge Protection**
  - Nginx reverse proxy with per-IP rate limiting, `Origin` checks, and early `401` enforcement.
  - Spring Security + JWT authentication (`POST /auth/signup`, `POST /auth/login`) with BCrypt password hashing.
- **Events & Static Venue Layout**
  - Show listing (`GET /api/v1/events`) and Redis-cached venue layouts (`GET /api/v1/events/{eventId}/layout`).
  - Idempotent startup seeder (`ShowSeeder`) controlled via `APP_SEED_ENABLED`, generating isolated date-keyed screenings with 150 seats (`A1`–`J15`).
- **Two-Room Virtual Waiting Room**
  - Redis Sorted Sets (`queue:event:{eventId}` and `active:event:{eventId}`) with per-showtime isolation.
  - Distributed admission & eviction worker using Redisson `RLock`.
  - Queue status polling (`GET /api/v1/events/{eventId}/queue/status`) with active-room recovery and **pending-checkout hold recovery** (`PENDING_CHECKOUT`).
- **Live Seat Map & Atomic Multi-Seat Locking**
  - Live availability polling (`GET /api/v1/events/{eventId}/seats/status`) returning sanitized masks (`AVAILABLE`, `HELD`, `SELECTED`, `BOOKED`).
  - Stampede-safe Redis hydration from PostgreSQL (`SETNX` lock + `503 Service Unavailable` with configurable `Retry-After`).
  - Atomic multi-seat holds (`POST /api/v1/events/{eventId}/seats/lock`) executed via Redis Lua script with a 10-minute TTL.
- **Checkout, Cancel & Simulated Payment**
  - Idempotent checkout initiation (`POST /api/v1/bookings/checkout`) that evicts the shopper from `active:event:{eventId}` to admit the next waiting user.
  - Hold release / seat change (`POST /api/v1/bookings/{bookingId}/cancel`).
  - Simulated payment confirmation (`POST /api/v1/bookings/{bookingId}/confirm`) committing `booked_seats` (guarded by `UNIQUE (event_id, seat_id)`), writing `outbox_events`, and marking Redis seats `BOOKED`.
- **Frontend (React + TypeScript + Vite)**
  - Login / Signup, Upcoming Shows Dashboard, Virtual Waiting Room, Seat Map with live hold countdown timer, and Checkout pages.
  - Enforces admission redirects on `403` and clears stale holds automatically after payment or expiry.

> **Planned next:** RabbitMQ delayed hold-expiry cleanup (`dlx.hold.expired`) and transactional outbox relay.

## Tech Stack

- **Backend:** Java 21, Spring Boot 4.2.0, Spring Security (JWT), Spring Data JPA, Redisson 3.40.0
- **Frontend:** React 19, TypeScript, Vite 8, Tailwind CSS v4, Zustand, Axios
- **Data & Edge:** PostgreSQL 17, Redis 7, Nginx 1.27
- **Deployment:** Multi-stage Dockerfiles (`backend/Dockerfile`, `frontend/Dockerfile`), Azure-ready SSL/TLS env configuration

## Architecture

```text
FlashGate/
├── backend/src/main/java/com/flashgate/
│   ├── domain/        # Pure models, enums, and domain exceptions
│   ├── application/   # Inbound/outbound ports and use-case services
│   ├── adapter/       # REST controllers, JPA/Redis adapters
│   └── config/        # Spring wiring, security, and seeder
├── frontend/src/
│   ├── domain/        # Pure TypeScript models
│   ├── adapters/      # API clients and React UI screens
│   └── config/        # Routes and UI copy
└── infra/nginx/       # Edge rate-limit and proxy template
```

Dependencies point strictly inward (`adapter` → `application` → `domain`).

## Local Setup

### Prerequisites
- Java 21+ (Maven Wrapper included)
- Node.js 22+
- Docker Desktop
- PostgreSQL running on `localhost:5432` with database `FlashGate`

### 1. Environment
Copy `.env.example` to `.env` and fill in `DB_PASSWORD` and `JWT_SECRET` (32+ bytes).

### 2. Infrastructure (Redis + Nginx)
```bash
docker compose up -d
```

### 3. Backend
```bash
cd backend
./mvnw spring-boot:run
```
*(Windows PowerShell: `.\mvnw.cmd spring-boot:run`)*

Runs on `http://localhost:8080`.

### 4. Frontend
```bash
cd frontend
npm install
npm run dev
```

Runs on `http://localhost:5173`.

## API Overview

| Method | Endpoint | Auth | Purpose |
|---|---|---|---|
| `POST` | `/auth/signup` | Public | Register user and issue JWT |
| `POST` | `/auth/login` | Public | Authenticate user and issue JWT |
| `GET` | `/api/v1/events` | Bearer | List upcoming `ON_SALE` shows |
| `GET` | `/api/v1/events/{eventId}/layout` | Bearer | Static venue layout (Redis cached) |
| `GET` | `/api/v1/events/{eventId}/queue/status` | Bearer | Join queue or recover active/checkout state |
| `GET` | `/api/v1/events/{eventId}/seats/status` | Bearer | Live seat masks (admitted shoppers only) |
| `POST` | `/api/v1/events/{eventId}/seats/lock` | Bearer | Atomically hold seats in Redis |
| `POST` | `/api/v1/bookings/checkout` | Bearer | Create idempotent `PENDING` booking |
| `POST` | `/api/v1/bookings/{bookingId}/cancel` | Bearer | Release held seats and return to queue |
| `POST` | `/api/v1/bookings/{bookingId}/confirm` | Bearer | Confirm simulated payment and book seats |

## Key Environment Variables

See [`.env.example`](.env.example) for the complete list. Important toggles for cloud/Azure deployments:

- `PORT` — HTTP port (default `8080`)
- `DB_SSLMODE` — `prefer` locally, `require` on Azure Database for PostgreSQL
- `REDIS_SSL` / `REDIS_PASSWORD` — set `REDIS_SSL=true` and port `6380` for Azure Cache for Redis
- `APP_SEED_ENABLED` — toggle startup sample show seeding (`true` / `false`)
- `CORS_ALLOWED_ORIGINS` — deployed frontend origin URL
- `VITE_API_BASE_URL` — backend base URL baked into the frontend build

## Tests & Build

```bash
# Backend tests
cd backend && ./mvnw test

# Frontend build
cd frontend && npm run build
```

