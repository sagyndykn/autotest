# Beta Career AutoTest

This repository contains the Beta Career AutoTest frontend and backend.

- `backend/` — Spring Boot API and scenario runner.
- `frontend/` — React application.

The authentication service is maintained separately and is not bundled here. Configure `AUTH_SERVICE_URL` and `JWT_SECRET` for the backend in its local environment. Do not commit local `.env` files or credentials.

## Run locally

Start MongoDB and the separate authentication service first. Then start the API from `backend/` with `mvn spring-boot:run`, and start the frontend from `frontend/` with `npm install` followed by `npm run dev`.
