# E-Commerce Platform with AI

Full-stack e-commerce with a **Spring Boot (Java 17)** backend, polyglot persistence
(PostgreSQL + MongoDB + Redis + Qdrant), an **AI recommendation engine** (collaborative
filtering + LLM shopping assistant), **Razorpay** payments, and a **React + Vite + Tailwind**
red/grey frontend.

## Live URLs

- Frontend (Vercel): https://e-commerce-with-ai-integration-y8ps.vercel.app/
- Backend API (Render): https://e-commerce-with-ai-integration.onrender.com/api

## Architecture

| Layer     | Choice |
|-----------|--------|
| Backend   | Spring Boot 3.5, Java 17, Maven, Spring Security + JWT, Spring AI |
| Catalog   | MongoDB (flexible product documents) |
| Orders / Users / Payments / Inventory | PostgreSQL |
| Cart / Session / Rate-limit | Redis |
| Vectors (similarity, "also buy") | Qdrant |
| AI        | Collaborative filtering + OpenAI-compatible LLM (chat, descriptions, embeddings) |
| Payments  | Razorpay (test mode, India) |
| Frontend  | React 18 + TypeScript + Vite + Tailwind (red/grey) |
| Runtime   | Docker Compose (one command) |

## Quick start

```bash
cp .env.example .env       # fill in RAZORPAY_* and OPENAI_* keys
docker compose up --build
```

- Frontend: http://localhost:5173
- Backend API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/swagger-ui.html

## Production deployment

### Render (Backend)

Set these env vars in Render Dashboard → ecommerce-backend → Environment:

| Key | Value |
|-----|-------|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_POSTGRES_URL` | `jdbc:postgresql://<host>:5432/<db>` |
| `DB_POSTGRES_USER` | `<user>` |
| `DB_POSTGRES_PASSWORD` | `<password>` |
| `SPRING_DATA_MONGODB_URI` | `mongodb+srv://<user>:<pass>@<cluster>.mongodb.net/<db>?retryWrites=true&w=majority` |
| `SPRING_REDIS_URL` | `redis://<host>:6379` |
| `QDRANT_URL` | `<host>:6334` (host:port, no `https://`) |
| `QDRANT_API_KEY` | `<qdrant-api-key>` |
| `OPENAI_API_KEY` | `<openai-api-key>` |
| `RAZORPAY_KEY_ID` | `<razorpay-key-id>` |
| `RAZORPAY_KEY_SECRET` | `<razorpay-key-secret>` |
| `RAZORPAY_WEBHOOK_SECRET` | `<razorpay-webhook-secret>` |
| `JWT_SECRET` | `<256-bit-secret>` |
| `CORS_ALLOWED_ORIGINS` | `https://e-commerce-with-ai-integration-y8ps.vercel.app` |

### Vercel (Frontend)

Set these env vars in Vercel Dashboard → Project → Settings → Environment Variables:

| Key | Value |
|-----|-------|
| `VITE_API_BASE_URL` | `https://e-commerce-with-ai-integration.onrender.com/api` |
| `VITE_RAZORPAY_KEY_ID` | `<razorpay-key-id>` |

## Repo layout

```
docker-compose.yml     # all 6 services
backend/               # Spring Boot service
frontend/              # Vite React SPA
```

## Key API areas

- `/api/catalog/*` — products & categories (Mongo)
- `/api/cart/*` — Redis-backed cart
- `/api/orders/*`, `/api/payments/*` — orders + Razorpay checkout + webhook
- `/api/events` — behavior tracking (view / cart / purchase)
- `/api/recommendations/*` — "for you" & "customers also buy"
- `/api/assistant/chat` — LLM shopping assistant

## Notes

- Razorpay keys are required to exercise checkout; the flow returns a clear error if absent.
- LLM features degrade gracefully when `OPENAI_API_KEY` is unset (recommendations still work
  via collaborative filtering).
- See `RAZORPAY_SETUP.md` for Render + Vercel deployment steps.
