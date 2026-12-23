# Deployment

## Build and publish images

The GitHub Actions workflow builds the frontend and backend on pushes and pull requests to `dev` and `main`. On a push to `main`, it publishes these images to GitHub Container Registry:

- `ghcr.io/sagyndykn/autotest-backend:latest` and a commit-specific tag.
- `ghcr.io/sagyndykn/autotest-frontend:latest` and a commit-specific tag.

The workflow builds the application but does not deploy to a public host. Tests were removed from this repository; the workflow compiles/packages the backend and builds the frontend. Run the manual acceptance steps in `docs/ACCEPTANCE.md` before a release.

## Prepare a host

1. Install Docker Engine and Docker Compose on the host.
2. Provide a MongoDB URI, authentication-service URL, and matching JWT signing secret. Use a dedicated test database for generated orders.
3. Copy `.env.production.example` to `.env` and set the image tags, ports, API URL, allowed frontend origin, and required secrets.
4. Ensure the host can reach the authentication service and the configured order verification service.
5. Run `docker compose --env-file .env -f docker-compose.prod.yml pull` followed by `docker compose --env-file .env -f docker-compose.prod.yml up -d`.
6. Check `http://<host>:<API_PORT>/actuator/health/readiness` and open the frontend at `APP_ORIGIN`.

The production Compose ports bind to loopback. Put a TLS reverse proxy in front of the frontend and expose the API through the frontend proxy only. Do not publish the backend port directly to the public internet.

## Order database lookup

Set `ORDERS_VERIFICATION_BASE_URL` to the root of a trusted MonitorHub lookup service. The AutoTest backend makes a read-only request to `/api/order/mailNo?mailNo=...&type=ALI1688|TEMU`. It does not connect directly to the merchant database. The UI distinguishes `FOUND`, `NOT_FOUND`, `NOT_CONFIGURED`, `UNSUPPORTED`, and `ERROR` states.

Keep this endpoint private to the application network when possible. Do not expose database lookup credentials to the browser; the request is made by the backend.

## Rollback

Pin `BACKEND_IMAGE` and `FRONTEND_IMAGE` to a commit-specific tag. To roll back, restore the previous two tags in `.env` and rerun `docker compose --env-file .env -f docker-compose.prod.yml up -d`.
