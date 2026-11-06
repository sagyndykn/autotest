# Weeks 11–12: deployment preparation and scenario runs

## Plan

- Prepare the platform for automated deployment.
- Build a screen to run and monitor scenarios, with results split into two clear outcomes.

## Delivered implementation

- Added an authenticated scenario-run API. It executes active steps in order, records each run in MongoDB, skips inactive steps, and stops after a request cannot be executed.
- Added separate run outcomes for HTTP execution and validation. A completed HTTP request can pass execution while failing its validation rules; both results remain visible.
- Added the **Scenario runs** screen: choose and run a scenario, see per-step response and rule results, and browse recent saved runs.
- Added a shortcut from a scenario's detail page to start a run of that scenario.
- Added Dockerfiles for the API, authentication service and frontend, plus a local Compose stack with readiness checks and frontend API proxying.
- Added a production Compose file that requires external MongoDB URIs and deployment secrets.
- Added a GitHub Actions workflow that builds and publishes tagged container images to GHCR from the `main` branch.

## API

All routes require the existing Bearer token.

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/scenarios/{scenarioId}/runs` | Execute active steps in order and return the full run |
| GET | `/api/scenario-runs?limit=25` | List up to 100 recent run summaries |
| GET | `/api/scenario-runs/{runId}` | Read a saved run with each step's execution and validation results |

At run level, `executionOutcome` and `validationOutcome` each have their own status. `status` is the overall result. Per-step reports retain the HTTP result and validation rules separately.

## Manual walkthrough

1. Open **Scenario runs** and choose a scenario with active steps.
2. Start the run and watch the progress state while requests execute.
3. Review the **HTTP execution** and **Validation checks** summaries separately.
4. Expand a step result to inspect the response body and its rule outcomes.
5. Select an earlier row in **Recent runs** to reopen its saved details.
6. Open `DEPLOYMENT.md` and follow the local Compose instructions or configure the production Compose environment.

## Deployment boundary

Container builds and GHCR publication are automated. Automatic rollout to a public host still needs a selected host and deployment credentials; those were not part of the supplied plan, so the production Compose workflow documents the host-side pull and restart steps without placing credentials in the repository.
