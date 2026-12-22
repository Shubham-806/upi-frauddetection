# API Notes

Base URL for local development: `http://localhost:8080`. Authentication is not implemented; do not expose this service publicly.

## Transactions

### `GET /api/transactions/search`

Paged transaction search. Parameters: `page` (zero-based, default 0), `size` (1–100, default 100), `search` (matches transaction ID or customer ID), `fraud` (`true`/`false`), `riskLevel` (`LOW`, `MEDIUM`, `HIGH` using the latest stored assessment), `sortBy` (`timestamp`, `amount`, `transactionId`) and `direction` (`ASC`/`DESC`). The legacy `GET /api/transactions` remains available.

Response envelope:

```json
{
  "content": [],
  "page": 0,
  "size": 100,
  "totalElements": 10732,
  "totalPages": 108,
  "sortBy": "timestamp",
  "sortDirection": "DESC"
}
```

The counts above are an example of the envelope, not a live API response.

### `GET /api/customers/{customerId}/transactions`

Returns the customer's transaction history using `page` and `size` (maximum 100) pagination.

## Risk assessment

### `GET /api/risk/{transactionId}`

Returns the latest stored assessment without making another ML request. If there is no assessment yet, computes and stores the first one. The response marks `assessment_source` as `CACHED` or `FRESH` accordingly.

### `POST /api/risk/{transactionId}/reassess`

Explicitly requests a new prediction and appends a new row to risk assessment history. Optional reason is limited to 500 characters.

Request:

```json
{"reason":"Investigator requested a fresh assessment"}
```

Response example (values illustrative):

```json
{
  "fraud_probability": 0.82,
  "risk_score": 82,
  "risk_level": "HIGH",
  "reasons": ["Transaction originated from a new device"],
  "assessment_id": 101,
  "created_at": "2026-12-21T12:30:00",
  "assessment_source": "REASSESSMENT",
  "reassessment_reason": "Investigator requested a fresh assessment"
}
```

The numeric values above show response shape only; they are not a captured prediction. Existing Python fields (`fraud_probability`, `risk_score`, `risk_level`, `reasons`) retain their names. Metadata values are `FRESH`, `CACHED`, or `REASSESSMENT` for the current request.

### `GET /api/risk-assessments`

Returns stored assessments. This endpoint is currently unpaginated and is scheduled for API pagination work.

### `GET /api/risk-assessments/transaction/{transactionId}`

Returns assessment history ordered by creation time and assessment ID descending.

## Fraud cases

### `GET /api/cases` and `GET /api/cases/{id}`

Return case summaries. The list is not paginated yet.

### `PUT /api/cases/{id}`

Updates case workflow fields. Database IDs, transaction IDs and timestamps are not accepted from the request body.

```json
{
  "status":"UNDER_REVIEW",
  "priority":"HIGH",
  "assignedTo":"investigator-001",
  "investigatorNotes":"Reviewing the transaction indicators.",
  "decision":"PENDING"
}
```

Allowed status values are `OPEN`, `UNDER_REVIEW`, `RESOLVED`; priorities are `LOW`, `MEDIUM`, `HIGH`; decisions are `PENDING`, `CONFIRMED_FRAUD`, `FALSE_POSITIVE`. Resolved cases cannot be reopened. Non-resolved cases require `PENDING`; resolved cases require a final decision.

### `GET /api/cases/{id}/audit`

Returns append-only case audit events in timestamp and event-ID order. Current actor attribution uses the assigned investigator value supplied by the caller; authentication is not implemented, so that value is not an authenticated identity.

## Errors

The current global error shape is:

```json
{
  "timestamp": "2026-12-21T12:30:00Z",
  "status": 503,
  "error": "Service Unavailable",
  "message": "Risk prediction service is unavailable",
  "path": "/api/risk/TXN_123/reassess"
}
```

Current handlers map missing transaction/customer/case to 404, invalid input to 400, invalid transitions to 409, invalid state/decision combinations to 422, data constraint conflicts to 409, and ML service failures to 503. OpenAPI generation and API-level verification remain pending.
