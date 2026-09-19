# Weeks 7-8: API, integration management and data adapters

## Completed scope

- Existing scenario and step CRUD/run APIs remain available under `/api`.
- Integration registry supports list, create, read, update and delete.
- Integration names and HTTP(S) base URLs are validated; duplicate names are rejected.
- Secrets are accepted as write-only fields and omitted from API responses. Updating without a secret preserves it. Secret-based request signing is outside this checkpoint.
- Each integration has source-to-destination JSON field mappings.
- The integration editor saves mappings and previews transformed sample JSON using the backend adapter.
- A step can reference an integration by ID and use a relative request path. At execution time, the current base URL and mappings are applied to a copy of the request.
- Direct URL steps keep their previous behavior. A deleted integration produces an execution failure with a clear error.

## API

All endpoints require the existing Bearer token.

| Method | Path | Purpose |
|---|---|---|
| GET/POST | /api/integrations | List/create integrations |
| GET/PUT/DELETE | /api/integrations/{id} | Read/update/delete integration |
| POST | /api/integrations/{id}/adapt | Transform a sample JSON payload without sending it externally |
| GET/POST | /api/scenarios | List/create scenarios |
| GET/PUT/DELETE | /api/scenarios/{id} | Read/update/delete scenario |
| GET/POST | /api/scenarios/{id}/steps | List/create scenario steps |
| GET/PUT/DELETE | /api/steps/{id} | Read/update/delete step |
| POST | /api/steps/{id}/run | Execute a step and validate its response |

Mapping example:

```json
{"mailNo":"tracking_number","buyer.name":"recipient.full_name","items":"products"}
```

Empty mappings preserve the input. Configured mappings emit only selected fields. Values retain their JSON types, including null and whole arrays. Paths address object fields; array indexing and wildcard paths are not supported. Missing source fields and overlapping destination paths are rejected.

## Manual walkthrough

1. Open Integrations and register a test service.
2. Click its pencil button, set the mappings above and save.
3. Preview `{"mailNo":"JP123","buyer":{"name":"Test Buyer"},"items":[{"sku":"A1"}]}`.
4. Confirm tracking_number, recipient.full_name and products appear in the output.
5. Create a scenario step, select the integration, enter `/orders` and a matching JSON body.
6. Run the step against a test receiver. Check the received payload and the execution/validation outcomes.
7. Change an integration base URL and confirm saved steps use the updated address without editing each step.

## Validation commands

- Backend: `mvn test`
- Frontend: `npm run build` and `npm run lint`
