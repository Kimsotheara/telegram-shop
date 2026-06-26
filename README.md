# Telegram Shop 🛍️

A production-shaped **Telegram bot for selling products**, backed by a Spring Boot
REST API and PostgreSQL. Shoppers browse categories, build a cart, and check out —
entirely inside Telegram chat. The same REST APIs can later power a Vue.js admin
dashboard or a mobile app.

Rebrand it for a **coffee shop, plant store, restaurant, clothing shop, or
pharmacy** just by changing the products and branding — no code changes needed.

## Stack

- **Backend:** Java 17, Spring Boot 3.4.1, Spring Data JPA, MapStruct, Lombok
- **Bot:** `telegrambots` 6.9 (long-polling for dev, webhook-ready)
- **DB:** PostgreSQL 16
- **Docs:** OpenAPI / Swagger UI

## Layout

```
telegram-shop/
├── backend/
│   └── src/main/java/com/theara/shop/
│       ├── controller/        REST API (categories, products, orders)
│       ├── service/ + impl/   business logic (shared by bot + REST)
│       ├── repository/        Spring Data JPA
│       ├── entity/            JPA entities (+ soft-delete Audit base)
│       ├── dto/               request/response models
│       ├── mapper/            MapStruct entity↔DTO
│       ├── telegram/
│       │   ├── ShopBot            long-polling transport
│       │   ├── UpdateDispatcher   transport-agnostic router (webhook-ready)
│       │   ├── TextRenderer       message bodies
│       │   ├── BotReplies         outbound method builders
│       │   ├── handlers/          command / callback / text(FSM) handlers
│       │   ├── keyboards/         inline keyboard factory
│       │   ├── callbacks/         compact <64-byte callback encoding
│       │   └── session/           per-chat checkout state (FSM)
│       └── config/            BotProperties
├── database/                  schema reference
├── docker/                    docker-compose (PostgreSQL)
└── docs/SETUP.md              step-by-step setup
```

## Quick start

```bash
# 1. database
docker compose -f docker/docker-compose.yml up -d

# 2. create the bot with @BotFather, grab the token (see docs/SETUP.md)

# 3. run
cd backend
BOT_TOKEN="123456:your-token" BOT_USERNAME="your_shop_bot" ./gradlew bootRun
```

Send `/start` to your bot. Full guide: **[docs/SETUP.md](docs/SETUP.md)**.

> The backend boots even without a token (REST + Swagger work); the bot only
> connects once a valid `BOT_TOKEN` is set.

## Bot flow

`/start` → categories → product list (paginated) → product detail → ➕ add to cart
→ 🛒 cart (±/remove) → ✅ checkout → address → phone → confirm → order placed.

## What's implemented vs. next

| Done | Next (scaffolded for) |
|------|-----------------------|
| Browse catalog, cart, checkout → Order | Payments (Telegram Payments) |
| Product images (REST upload + in-bot `/setimage`, base64 in DB) | Webhook controller (`bot.mode=webhook`) |
| Vue.js admin dashboard (categories, products+images, orders) | More in-bot admin (add/edit products) |
| REST API + Swagger | Order status notifications to admins |
| Update de-duplication (idempotency) | |
| Checkout conversation FSM | |
| Soft-delete + auditing | |
```

## Admin dashboard

A Vue 3 admin lives in [`frontend/`](frontend/) — manage categories, products
(with image upload), and orders. Run the backend, then:

```bash
cd frontend && npm install && npm run dev   # http://localhost:5174
```
