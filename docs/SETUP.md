# Telegram Shop — Setup

A reusable Telegram shopping bot + REST backend. Rebrand it for a coffee shop,
plant store, pharmacy, etc. by editing the catalog — no code changes needed.

## 1. Create the bot with BotFather

1. Open Telegram, chat with [@BotFather](https://t.me/BotFather).
2. `/newbot` → choose a name and a `username` ending in `bot`.
3. Copy the **HTTP API token** it gives you (looks like `123456:ABC-DEF...`).
4. Optional, recommended: `/setcommands` and paste:
   ```
   start - Start shopping
   menu - Browse categories
   cart - View your cart
   help - How to use the bot
   ```

## 2. Start PostgreSQL

```bash
docker compose -f docker/docker-compose.yml up -d
```

This creates the `telegram_shop` database (user `postgres` / pass `123456`,
matching `application.yml`). Hibernate creates the tables on first boot and
`data.sql` seeds a sample catalog.

## 3. Run the backend

The token is read from the `BOT_TOKEN` env var — **never commit a real token**.

```bash
cd backend
BOT_TOKEN="123456:your-real-token" \
BOT_USERNAME="your_shop_bot" \
BOT_ADMIN_IDS="111111111" \
./gradlew bootRun
```

- Without `BOT_TOKEN`, the app still boots so you can use the REST API and
  Swagger UI — the bot just doesn't connect (see `ShopBot`'s guard).
- Swagger: http://localhost:8091/swagger-ui.html
- Health: http://localhost:8091/actuator/health

Then open Telegram, find your bot, and send `/start`.

## 4. Find your Telegram user id (for admin access)

Message [@userinfobot](https://t.me/userinfobot); it replies with your numeric id.
Put it in `BOT_ADMIN_IDS` (comma-separated for multiple admins).

## Architecture (why it's split this way)

```
Telegram  ──updates──►  ShopBot (long-polling)  ─┐
                                                 ├─►  UpdateDispatcher  ─►  handlers ─► services ─► DB
future:   ──webhook──►  WebhookController  ──────┘        (transport-agnostic core)
```

- **`telegram/`** — bot transport + handlers + keyboards + callbacks + session FSM.
- **`service/` + `repository/` + `entity/`** — business logic & data, reused by both
  the bot and the REST controllers (so a web/mobile admin app can share them).
- **Idempotency** — `processed_updates` records each `update_id` so a redelivered
  update can't double-charge a cart (important once you switch to webhooks).
- **Conversation state** — `bot_sessions` holds the per-chat checkout step, since
  Telegram updates are stateless.

## Switching to webhooks (production)

1. Set `bot.mode=webhook` and `bot.webhook.url=https://your-host/telegram/webhook`.
2. Add a `@RestController` that receives the update JSON and calls
   `updateDispatcher.dispatch(update)` — returning the resulting methods, or
   executing them via a sender. No handler changes required.
3. Register the webhook with Telegram (`setWebhook`) using a secret token and
   validate the `X-Telegram-Bot-Api-Secret-Token` header.

## Admin: setting a product image

Two ways, both store the image **base64-encoded in the `products.image` column**
(no files on disk):

1. **REST** — `POST /api/v1/products/{id}/image` (multipart field `file`). Download
   it back at `GET /api/v1/products/{id}/image`. Ready for the future dashboard.
2. **In the bot** — as an admin (your Telegram id must be in `BOT_ADMIN_IDS`):
   send `/setimage <productId>`, then send a photo. The bot downloads it, stores
   it on the product, and caches its Telegram `file_id` for instant re-sends.
   `/cancel` aborts.

## Not in this scaffold (intentional next steps)

- Payments (Telegram Payments / provider integration)
- Vue.js admin dashboard (the REST API is ready for it)
- More in-bot admin commands (add/edit products, view orders) — `BotProperties.isAdmin()` is ready
