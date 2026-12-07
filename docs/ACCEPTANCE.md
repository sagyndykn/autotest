# Final acceptance walkthrough

Use a development environment with the separate authentication service, a test MongoDB database, and approved test endpoints. Do not send generated orders to production systems.

## Scenarios and runs

1. Sign in and create a scenario with one HTTP GET step to a safe readiness endpoint.
2. Add a `status EQUALS 200` rule, save the step, and run the scenario. Confirm request execution and validation both pass.
3. Change the expected status to a different value and run again. Confirm HTTP execution passes while validation fails.
4. Disable the step and confirm the run reports it as skipped; re-enable it afterwards.
5. Open run history, filter by scenario and status, and reopen an earlier result.

## Test orders

1. Select Ali1688 or Temu, generate an order, and inspect its preview without sending it.
2. Send only to the approved development endpoint and confirm the HTTP status and response.
3. Use **Check database**. Confirm the UI reports `FOUND` after ingestion or `NOT_FOUND` before the order is stored. Retry after the integration finishes processing.
4. Repeat with no verification URL configured and confirm the UI reports `NOT_CONFIGURED` without claiming that the order was checked.
5. Select a registered integration and confirm unsupported database verification is explained while its HTTP response remains visible.

## Release checks

- `npm ci` and `npm run build` complete in `frontend/`.
- `mvn -B -DskipTests package` completes in `backend/`.
- `docker compose config --quiet` and the production Compose configuration validate with the required environment values.
- Readiness is `UP`; Swagger UI loads; setup and deployment instructions match the environment.
