# Deployment preparation

The project can run as four containers: the React interface, scenario API, authentication service and MongoDB. The local Compose stack builds the images; the GitHub Actions workflow publishes the three application images to GitHub Container Registry when changes land on `main`.

## Run locally with Docker Compose

1. Copy `.env.example` to `.env`.
2. Keep the demo credentials only for local development. Replace them and `JWT_SECRET` before exposing the application outside your machine.
3. Start the services with `docker compose up --build -d`.
4. Open `http://localhost:8080`. The demo operator ID and password are the values in `.env`.
5. Check status with `docker compose ps` and service logs with `docker compose logs -f backend auth-service`.

The frontend is served by Nginx. It forwards `/api`, `/swagger-ui`, `/v3/api-docs` and health requests to the backend, so the browser uses one origin. MongoDB is available only inside the Compose network and its data is stored in the `mongo-data` volume.

## Publish images

Place the project at the repository root and push to the `main` branch. The workflow builds and publishes `backend`, `auth-service` and `frontend` images tagged with the commit SHA and `latest`. GitHub Actions uses its repository-scoped `GITHUB_TOKEN`; enable package publishing for the repository if required by its organization settings.

## Start on a deployment host

1. Copy `.env.production.example` to `.env` on the host.
2. Set `IMAGE_NAMESPACE` to the published GHCR namespace and choose an immutable `IMAGE_TAG` (prefer the commit SHA).
3. Set separate MongoDB database URIs for the application and auth service, a long random `JWT_SECRET`, a unique operator password, the merchant API URL and the public frontend origin.
4. Authenticate to GHCR if the packages are private, then run `docker compose -f docker-compose.prod.yml pull` and `docker compose -f docker-compose.prod.yml up -d`.
5. Put a TLS-enabled reverse proxy or managed HTTPS endpoint in front of the exposed frontend port. The internal API and auth service ports are not published to the host.

The repository prepares and publishes deployable images; automatic rollout to a specific host still needs that host's address, access method and deployment credentials. Those details are intentionally kept out of source control.
