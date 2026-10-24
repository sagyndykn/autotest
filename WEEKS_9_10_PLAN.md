# Beta Career — plan for weeks 9–10

## Goal

Make the existing scenario runner reliable to configure and easier to use: provide a consistent API error contract, document and configure the services, and complete the scenario and step editors. The work follows items 9–10 in the Beta Career plan.

## Plan sources and scope

- The week-by-week objectives come from `Beta_Career_Plan.pdf`: weeks 9–10 cover error handling, documentation, configuration, scenario management, and the individual step editor.
- `the previous MonitorHub implementation plan` is a more detailed plan for the previous MonitorHub implementation. Its phase 9–10 adds a starter scenario template and a step editor for both HTTP and database-query steps, reusing saved accounts and database connections.
- The current Beta Career backend defines only `HTTP_REQUEST` steps and has no saved Account or Database resources. The week 10 baseline below includes a starter scenario template and a complete editor for the currently supported HTTP step. Database-query steps and reusable database credentials require a separate backend design and should not be presented as already-supported behavior.

## Current baseline

- Backend: Spring Boot, MongoDB and authenticated `/api` endpoints for scenarios, steps, integrations and order preview/send.
- Scenario and step APIs already have `PUT` endpoints. The frontend client currently has no update methods for either resource.
- The scenarios screen can list, create and delete scenarios. The detail screen can add, run and delete steps. The step form supports an integration or direct URL, JSON body and validation rules, but only in create mode.
- Swagger UI is available at `/swagger-ui` through the existing Springdoc dependency.
- A global exception handler already handles not-found, invalid arguments, request validation, malformed JSON and unexpected errors. Its unexpected-error response currently includes the exception message, which can reveal implementation details.
- Service ports, MongoDB addresses, auth URL, JWT values, timeouts and integration host already have some environment-variable overrides in `application.properties`; consolidate and document these settings before adding more configuration.

## Week 9 — dependable API and service setup

1. Define a common error response: `timestamp`, stable `code`, safe user-facing `message`, optional field errors, and a request/correlation ID. Keep HTTP status codes meaningful. Do not return exception text or stack traces for unexpected failures.
2. Map validation errors to their field names so the frontend can show them beside the relevant input. Preserve clear execution errors in a step's execution result; an HTTP response that failed a validation rule remains a separate outcome.
3. Review configuration for backend, auth service, MongoDB, browser origins, JWT, auth-service URL, request timeouts and merchant host. Document local and test settings, require secrets through the environment outside local development, and prevent the seeded demo administrator/default signing secret from silently becoming a production setting.
4. Add or verify service health/readiness reporting and useful startup errors for unavailable MongoDB or auth service. Logs should identify a request and service without recording passwords, signing secrets or full sensitive order payloads.
5. Complete the OpenAPI descriptions: group operations by resource, describe bearer authentication, document request/response schemas and error statuses, and add safe examples. Keep `/swagger-ui` as the API reference.
6. Verify the API contract using representative success, missing-resource, malformed JSON, validation and unexpected-error cases, and write a short local startup/configuration guide.

**Week 9 deliverable:** predictable errors, documented configuration and an API reference that a tester can use to set up the project.

## Week 10 — scenario management and step editor

1. Complete scenario editing in the UI using the existing scenario `PUT` API: edit the name and description, save/cancel, and refresh the displayed values. Keep create, list and delete behavior.
2. Add a starter template of common HTTP steps so a newly created scenario can start with a useful sequence instead of an empty detail screen.
3. Refactor the step form to support both create and edit. Load an existing step into the form and save changes through a new frontend `stepsApi.update` method and the existing backend `PUT /api/steps/{id}` endpoint.
4. Cover the fields needed to reproduce a request: step name/description, target integration or direct URL, HTTP method, headers, JSON body, active state and validation rules. Validate JSON before save and preserve values when switching between form states.
5. Make step order editable with clear move-up/move-down controls. Persist `orderIndex` through the existing step update API, then reload the ordered list to confirm it sticks.
6. After saving a step, show its updated definition. Running it should keep the current distinct display for request execution and validation; editing or rerunning should clear stale results where appropriate.
7. Add clear loading, empty, field-error and save-failure states, and retain a confirmation before deleting a scenario or step.
8. Walk through create → edit scenario → add step → edit request and validation → reorder → run → confirm both the HTTP result and rule result.

**Week 10 deliverable:** a complete scenario list/detail flow and an editor for adding, updating, ordering and running steps.

## Proposed implementation order

- Start with the API error contract and configuration review, since frontend field errors and service startup depend on those decisions.
- Document the current APIs and local startup settings.
- Add the frontend update methods and scenario edit UI.
- Upgrade the step form to create/edit mode, then add ordering and execution-result polish.
- Finish with one manual walkthrough across a direct-URL step and an integration-backed step.

## Scope boundary

Automated deployment and scenario-run monitoring are in weeks 11–12 of the plan. Checking whether a sent order exists in a merchant database is a separate later capability; weeks 9–10 should leave room for it without claiming it is implemented.
