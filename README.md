# Beta Career AutoTest

This repository contains the Beta Career AutoTest frontend and backend.

- `backend/` — Spring Boot API and scenario runner.
- `frontend/` — React application.

The authentication service is maintained separately and is not bundled in this repository. Compose runs MongoDB, the API, and the frontend. The API expects the separate authentication service at `AUTH_SERVICE_URL`; if it runs on the host computer, the default is `http://host.docker.internal:8082`.

## Run with Docker Compose

1. Copy `.env.example` to `.env`.
2. Set `JWT_SECRET` to the same local signing secret used by the separate authentication service. Update `AUTH_SERVICE_URL` if that service runs elsewhere.
3. Run `docker compose up --build` from the project root.
4. Open `http://localhost:8080`. The API is available at `http://localhost:8081`; Swagger UI is at `http://localhost:8080/swagger-ui/`.

The login screen and protected API routes still require a valid account and token from the separate authentication service.
