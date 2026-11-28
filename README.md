# Corebyte Backend

Java 21 / Spring Boot 4.1.2 / PostgreSQL e-commerce API. Work in feature branches; open PRs into `develop`.

## Local configuration (Windows / PowerShell)

1. Copy `.env-example` to `.env` and choose a local database password. Do **not** commit `.env`.
2. Start PostgreSQL: `docker compose up -d postgres`.
3. Set the same `POSTGRES_DB`, `POSTGRES_PORT`, `POSTGRES_ADMIN_USER`, and `POSTGRES_ADMIN_PASSWORD` as **environment variables for the Spring Boot process** in IntelliJ Run Configurations. Docker Compose loading `.env` does not automatically pass it to IntelliJ.
4. Generate a unique 32-byte or longer random JWT HMAC signing key and put its Base64 representation into the `JWT_SECRET_BASE64` environment variable (never commit it).
5. For local Swagger access, set `APP_SWAGGER_PUBLIC=true` in the same Run Configuration. In production leave it false.
6. Start the API locally on port 8888: `.\\mvnw.cmd spring-boot:run`. For a compilation-only check: `.\\mvnw.cmd -DskipTests compile`.

## Database migrations — IMPORTANT

Flyway manages all schema changes. Hibernate uses `ddl-auto=validate` and **does not create missing tables**.

- **New empty database:** leave `FLYWAY_BASELINE_ON_MIGRATE=false`. Flyway applies V1 then V2 automatically.
- **Existing Hibernate-managed database:** stop the application, take a verified PostgreSQL backup, and compare the current schema with `V1__initial_schema.sql` (table names, columns, constraints and data) before migrating. Resolve any case-insensitive duplicate emails.
- Only if the existing schema matches the V1 baseline, set `FLYWAY_BASELINE_ON_MIGRATE=true` for the first startup. Flyway creates a version-1 baseline and applies V2. Return it to `false` immediately after successful baseline/migration. **Do not baseline an unverified database.** If the schema differs, adapt the migration plan before proceeding.
- `V2__secure_accounts_and_checkout_idempotency.sql` adds account token versioning and order idempotency request IDs. Merge the security and checkout PRs alongside this migration before starting the new application.

## Endpoint outline

- `POST /v1/corebyte-user` register an account (public)
- `POST /v1/auth/login` authenticate and obtain a 15-minute JWT (public)
- `GET /v1/corebyte-product` public product catalog
- `GET/PUT/DELETE /v1/me` get/update/deactivate current profile (Bearer token)
- `PATCH /v1/me/password` update password and invalidate prior JWTs
- `GET/POST/PUT/DELETE /v1/me/cart...` current user's cart (Bearer token)
- `POST /v1/orders/checkout` create an order. Supply `Idempotency-Key: <UUID>` once per logical checkout; reuse the UUID for network retries.
- `GET /v1/orders/me` current user's order history
- Admin CRUD endpoints are authorization restricted.

Orders record stock deductions and price snapshots; they **do not process payments**. Cancellation/restocking and payment confirmation require separate business workflows. Protect login against repeated failed attempts and use HTTPS before public deployment.

## Security and manual acceptance

- `.env` was previously tracked: rotate credentials that have ever been committed. Removing it from the latest commit **does not erase earlier Git history**.
- Verify: valid login, rejected invalid login, USER forbidden from ADMIN routes, account deactivation blocks JWT, password update invalidates old JWT, cart changes and checkout serialize correctly, checkout retries using the same UUID return one order, and Flyway migration status is healthy.
- Automated tests are not included in this set of changes by project request; manual validation does not prove concurrency or security correctness for production use.

## External retail offers (optional)

The authenticated endpoint `GET /v1/price-comparison/products/{productId}` uses the product's name to retrieve external Google Shopping listings through SerpApi. Set `SERPAPI_KEY` as a **server-only** environment variable (never inside the JavaScript frontend or Git). If missing, the endpoint returns HTTP 503. The server caches each product query for 20 minutes to reduce paid API usage.

The results contain merchant, title, BRL price, link and fetch timestamp. They may be related variants, not the exact SKU. Shipping/availability change and should be verified directly with the seller. **External prices do not change the Corebyte cart, checkout or database selling price.** The provider may require a paid plan or impose usage limits; do not assume it is free or available without a configured key.
