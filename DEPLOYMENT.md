# Deployment (Render + Neon + Vercel)

Render: deploy the repository's `main` branch using the included `Dockerfile` as a **Docker / free** web service.

Production environment variables (set in Render dashboard; never commit secrets):

- `SPRING_DATASOURCE_URL` — Neon Postgres JDBC URL, e.g. `jdbc:postgresql://<host>/<db>?sslmode=require`
- `SPRING_DATASOURCE_USERNAME` — Neon database role
- `SPRING_DATASOURCE_PASSWORD` — Neon role password
- `JWT_SECRET_BASE64` — unique random secret with at least 32 decoded bytes
- `APP_CORS_ORIGINS` — `https://corebyte-frontend.vercel.app`
- `APP_SWAGGER_PUBLIC` — `false`
- `FLYWAY_BASELINE_ON_MIGRATE` — `false`

Render provides `PORT`, and `server.port` uses it. The public health endpoint is `GET /actuator/health`. Flyway migrates a **new empty database** automatically. Existing databases must be backed up and reviewed first.

Vercel: set `VITE_API_URL` to the published Render HTTPS origin for Production and Preview, then trigger a new build. Vite embeds `VITE_API_URL` at build time.

**Security / product scope:** Never put JWT, Neon, or SerpApi secrets in Vercel frontend variables. `SERPAPI_KEY` is optional and stays in Render. Public users can register; no public admin registration exists. Orders do not charge payments; don't position checkout as a paid purchase. Use HTTPS and monitor logs.
