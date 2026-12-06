# E-Commerce Platform with AI — Implementation Plan

## Goal
A full-stack, polyglot-persistence e-commerce app: **Spring Boot (Java 25)** backend,
**React + Vite + TS + Tailwind** red/grey frontend, **AI** that tracks what customers
browse/buy and drives suggestions (collaborative filtering + LLM shopping assistant),
**real Stripe** payments, all running via **Docker Compose**.

## Decisions (locked)
- Scope: full monorepo, phased delivery.
- DBs (polyglot): PostgreSQL (users/orders/payments/inventory), MongoDB (catalog),
  Redis (cart/session/rate-limit), Qdrant (vector embeddings for similarity + "also buy").
- AI: hybrid — custom collaborative-filtering engine (event tracking → item-item
  similarity) + OpenAI-compatible LLM API (chat assistant, product descriptions,
  embeddings via Spring AI).
- Frontend: Vite + React 18 + TypeScript + Tailwind (red/grey design tokens),
  React Router, TanStack Query, Zustand, axios, `@stripe/stripe-js`.
- Payments: real Stripe Checkout (stripe-java SDK), keys via env.
- Runtime: one `docker compose up` for all 6 services.

## Repo layout
```
docker-compose.yml
.env.example
README.md
backend/    Spring Boot (Maven), pkg com.himanshu.ecommerce
frontend/   Vite React TS
```

## Backend design (Spring Boot 3.3+, Java 25, Maven)
- Packages: `catalog`, `inventory`, `cart`, `order`, `payment`, `user` (auth),
  `event` (behavior tracking), `recommendation` (CF), `assistant` (LLM), `common`.
- Spring Security + JWT (jjwt). REST + springdoc OpenAPI at `/swagger-ui.html`.
- Spring AI for OpenAI chat + embeddings + `QdrantVectorStore`.
- Persistence mapping:
  - JPA → Postgres: users, orders, order_items, payments, inventory.
  - MongoTemplate → Mongo: products (flexible attributes), categories.
  - RedisTemplate → Redis: cart (hash), sessions, rate-limit counters, event buffer.
  - Qdrant: product + user-taste vectors.
- Key endpoints: `/api/catalog/*`, `/api/cart/*`, `/api/orders/*`,
  `/api/payments/checkout` (+ Stripe webhook), `/api/events` (track),
  `/api/recommendations/*`, `/api/assistant/chat`.
- CF engine: ingest events (view/add-to-cart/purchase) → build item-item co-occurrence
  + embedding similarity → serve "customers also buy" / "recommended for you".
- Config via env; `docker-compose` healthchecks gate startup order.

## Frontend design (Vite React TS Tailwind)
- Tailwind theme: red primary (`#DC2626`-scale), grey neutrals, light/dark surfaces.
- Routes: Home, Catalog, Product detail, Cart, Checkout (Stripe), Orders,
  AI Assistant chat, recommendation rails.
- TanStack Query for server state; Zustand for cart; axios client with JWT.
- Stripe.js redirect for payment; order confirmation page.

## Phasing (implementation order)
1. **Phase 0 — Scaffold**: monorepo dirs, `docker-compose.yml` (postgres, mongo,
   redis, qdrant), `.env.example`, README, backend + frontend skeletons.
2. **Phase 1 — Backend foundation**: Spring Boot app, config, health, OpenAPI,
   Docker image, compose wiring, DB connections for all 4 stores.
3. **Phase 2 — Catalog + inventory**: Mongo product CRUD, Postgres inventory,
   seed data, list/detail APIs.
4. **Phase 3 — Users/auth**: Postgres users, JWT login/register, security filter.
5. **Phase 4 — Cart**: Redis-backed cart, add/update/remove, merge on login.
6. **Phase 5 — Orders + Stripe**: order creation, Stripe Checkout session, webhook,
   payment status, order history.
7. **Phase 6 — Tracking + CF recommendations**: `/api/events`, event ingestion,
   item-item similarity, Qdrant embeddings, recommendation endpoints.
8. **Phase 7 — LLM assistant**: chat endpoint, product descriptions, prompt wiring.
9. **Phase 8 — Frontend core**: theme, layout/nav, catalog, product, cart, checkout,
   orders pages wired to API.
10. **Phase 9 — Frontend AI surfaces**: recommendation rails, assistant chat UI,
    "recently viewed / also bought".
11. **Phase 10 — Integration + docs**: end-to-end flow, seed catalog, env docs,
    run instructions, basic tests (backend JUnit, frontend Vitest smoke).

## Validation
- Backend: `mvn test` (JUnit), manual Swagger checks, compose health.
- Frontend: `npm run build` + `npm run lint`, Vitest smoke.
- E2E: register → browse → add to cart → Stripe checkout (test mode) → order →
  recommendations reflect behavior → assistant chat responds.

## Open items (minor, decided in-progress)
- LLM provider base URL/model configurable via env (defaults to OpenAI).
- Stripe test-mode keys required in `.env` to exercise checkout; flow degrades
  gracefully with a clear error if keys absent.