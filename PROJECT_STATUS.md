# Project Status

## Completed and verified

- Phase 1 frontend TypeScript/production build passed after removing unused declarations.
- Python behavior feature calculator tests passed (2 tests); Python syntax compilation passed for the calculator and offline feature script.
- `git diff --check` passed for current changes.
- Latest frontend `npm run build` passed with the typed risk response and reassessment action.
- Project plan, status, architecture and initial API/README documentation are present; documentation describes unverified integrations as pending.
- Paginated transaction search supports customer/transaction search, fraud and latest-risk filters, stable sorting, and summary counts; the dashboard now uses it instead of fetching all transactions.

## Implemented, not verified

- Python/Java feature parity calculator and corresponding tests: Java tests have not run.
- Flyway dependencies, baseline configuration, and guarded V1 unique-case migration: no database was available to inspect or migrate.
- The pasted Spring Boot startup log showed Hibernate failing because Flyway auto-configuration had not run. Added `spring-boot-starter-flyway`; migration execution after this change remains unverified.
- The latest log confirms Flyway V1–V3 ran and Hibernate schema validation passed. Startup then failed because Boot 4 provides Jackson 3 `JsonMapper`, not the Jackson 2 `ObjectMapper` bean; code and dependencies were switched to Boot's Jackson 3 starter/API, but the fix still needs a local rerun.
- Existing Spring endpoints and ML integration: source exists, integration is not currently verified.
- Risk lifecycle code now reuses the latest assessment on GET, supports explicit reassessment, stores the optional reason, and configures ML timeouts. New Java tests and database migration remain unverified.
- Case lifecycle service validates status/priority/decision combinations, prevents resolved-case reopening, appends audit events, and uses PostgreSQL `ON CONFLICT DO NOTHING` for case creation. Schema constraints and audit migration V3 are added but not database-tested.
- Transaction search/customer history pagination, stable page metadata, and environment-based database, ML URL, timeout, and CORS settings are implemented; Java and PostgreSQL behavior remain unverified.

## In progress

- Phase 2 backend reliability: risk and case lifecycle code plus focused tests are in the working tree; Java/Maven verification is blocked by a silent, unresponsive Maven wrapper.

## Pending

- Inspect actual database duplicates and run safe migration.
- OpenAPI, paginated fraud-case filtering, and security preparation/authentication.
- ML dependency completeness and reproducible training evaluation.
- Kafka, Redis, RAG, agent, frontend improvements, authentication, full Docker, CI/CD, monitoring and deployment.
- Expand README/API/architecture documentation as later phases are verified.

## Failed or blocked checks

- Docker commands failed because Docker Desktop's Linux engine pipe is unavailable.
- The provided `spring-boot:run` log compiled 37 main and 5 test source files after Jackson was added, then failed during schema validation because the audit table was missing. A later local compile attempt did not return output in the tool environment.
- Java and javac launcher paths exist, but Java/Maven verification commands did not return output in this environment.
- Docker engine remains unavailable, so Flyway V1–V3 and database behavior are unverified.
- Python dependency import check previously failed because `pandas` is not installed in the current environment.

## Next recommended action

Run Java tests and apply V1–V3 after reviewing pre-existing duplicate/invalid case rows; then complete paginated case filtering and OpenAPI.
