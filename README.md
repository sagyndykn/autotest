# Beta Career AutoTest

Beta Career AutoTest lets an authenticated tester register integrations, create reusable scenarios, edit and run HTTP steps, and preview or send generated test orders.

## Start locally

Prerequisites: Java 17, Maven (or the included Maven wrapper), Node.js, npm, and MongoDB.

1. Start MongoDB locally, then start the identity provider used by the project at `http://localhost:8082`.
2. From `backend`, set the variables listed in `.env.example` in your shell or IDE run configuration. Spring Boot does not load `.env` files automatically. The API starts on port `8081` by default.
3. Run the API with `mvn spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).
4. From `frontend`, copy `.env.example` to `.env.local`, run `npm install`, then `npm run dev`.
5. Open the Vite URL, normally `http://localhost:5173`, and sign in through the identity provider.

Keep `JWT_SECRET` identical in the API and identity provider. Use a generated secret outside local development; the API rejects its built-in development key when started with the `prod` or `production` profile. Never commit secrets or real integration credentials.

## Configuration

The API reads `SERVER_PORT`, `MONGO_URI`, `JWT_SECRET`, `AUTH_SERVICE_URL`, `MERCHANT_API_BASE_URL`, `CORS_ALLOWED_ORIGINS`, `HTTP_CONNECT_TIMEOUT_MS`, and `HTTP_READ_TIMEOUT_MS`. The frontend reads `VITE_API_BASE_URL`. Examples are in `backend/.env.example` and `frontend/.env.example`.

## API reference and health

- Swagger UI: `http://localhost:8081/swagger-ui`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`
- Health/readiness: `http://localhost:8081/actuator/health` and `/actuator/health/readiness`

All `/api/**` endpoints require a Bearer token except `/api/auth/login`. Errors use a stable response shape: `timestamp`, `code`, `message`, `fieldErrors`, and `requestId`. Unexpected errors are logged with the request ID while the response hides internal exception details.

## Scenario workflow

Create or edit a scenario from the Scenarios screen. Open it to add or edit HTTP steps, set target, method, headers, JSON body and validation rules, toggle active state, reorder steps, and run an individual step. The Scenario runs screen runs all active steps in order, stores a run history, and separates the HTTP execution outcome from the validation outcome. The run stops after a request cannot execute; an assertion failure is reported separately and does not hide later step results. Direct URLs and registered integrations are supported. The editor checks JSON before saving.

Run API routes are `POST /api/scenarios/{scenarioId}/runs`, `GET /api/scenario-runs?limit=25`, and `GET /api/scenario-runs/{runId}`. For request and response schemas, use Swagger UI.

## Container deployment

The project includes a local Docker Compose stack and a GitHub Actions workflow that publishes backend, auth-service, and frontend images to GHCR from `main`. Start locally with `docker compose up --build -d`; open `http://localhost:8080`. Production Compose uses external MongoDB URIs and requires deployment secrets. See [DEPLOYMENT.md](DEPLOYMENT.md) before exposing it publicly.

The current runner supports HTTP steps; database-query steps and saved database connections are not part of this version.
