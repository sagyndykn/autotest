# Beta Career AutoTest

AutoTest is a scenario runner for sending HTTP requests to configured test integrations and checking their responses.

## Services

- `frontend/` — React application for integrations, test orders, scenarios, and run history.
- `backend/` — Spring Boot API and scenario execution engine.
- MongoDB — local Compose service for scenarios, steps, integrations, and run history.
- Authentication service — separate service; it issues the bearer token used by the API.

## Run locally with Docker Compose

1. Copy `.env.example` to `.env`.
2. Set `JWT_SECRET` to the same signing secret as the authentication service and set `AUTH_SERVICE_URL` to its reachable URL.
3. Set `ORDERS_VERIFICATION_BASE_URL` to the root URL of the read-only MonitorHub order lookup API to enable database checks for Ali1688 and Temu. Leave it empty to disable the check. The AutoTest API adds `/api/order/mailNo` and sends `mailNo` and `type` query parameters.
4. Run `docker compose up --build` from the project root.
5. Open `http://localhost:8080`. The API is at `http://localhost:8081`; Swagger UI is at `http://localhost:8080/swagger-ui/`.

The API uses `/actuator/health/readiness` for its readiness check. The frontend and protected API routes require a valid account from the separate authentication service.

## Feature scope

- Test orders can be generated, edited, previewed, and sent to Ali1688, Temu, or a verified registered integration.
- After sending an Ali1688 or Temu order, **Check database** queries the configured read-only lookup API. It reports whether the order exists without returning the stored customer record.
- Database verification for other registered integrations requires a provider-specific lookup service and is reported as unsupported.
- Scenarios contain ordered HTTP steps and response validation rules. Run history stores request execution and validation outcomes separately.

## Configuration

See `.env.example` for the Compose environment variables. `backend/src/main/resources/application.properties` documents their defaults. Never use production credentials or production databases for generated test orders.

## Release and deployment

See [DEPLOYMENT.md](DEPLOYMENT.md) for production Compose, CI image publishing, and host setup. See [docs/ACCEPTANCE.md](docs/ACCEPTANCE.md) for the final manual acceptance walkthrough.
