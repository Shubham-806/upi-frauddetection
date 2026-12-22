# Project Implementation Plan

## Current project status

The repository contains a React/Vite dashboard, a Spring Boot/JPA API, a Python FastAPI/XGBoost prediction service, CSV-based synthetic data, and a PostgreSQL schema. Phase 1 feature parity work, risk lifecycle, case lifecycle, audit entities, validation, and structured API errors are in the working tree. Frontend and Python feature checks passed; Java Maven tests have not completed. Flyway V1–V3 have not been run against a database.

## Existing architecture

```text
React + TypeScript + Axios -> Spring Boot REST/JPA -> PostgreSQL
                                      |
                                      +-> FastAPI -> XGBoost model artifact
Python data generator -> CSV files -> PostgreSQL loader
```

Docker Compose currently defines PostgreSQL only. Kafka, Redis, pgvector retrieval, AI agents, authentication, full-container development, AWS deployment, and CI/CD are not verified as implemented.

## Phases and dependencies

| Order | Phase | Main dependencies | Verification |
|---|---|---|---|
| 1 | Repository audit and core stabilization | Existing source and local toolchains | Frontend build, Java tests/build, Python tests/API startup, DB connectivity |
| 2A | Database integrity and migrations | PostgreSQL state; manual resolution if duplicates exist | Flyway migration and schema validation |
| 2B | Risk assessment lifecycle | Existing ML contract, PostgreSQL migration | Cached GET, explicit reassessment, history, ML failure tests |
| 2C | Fraud case lifecycle and audit trail | Unique case invariant, migration | State-transition, concurrency, and audit tests |
| 2D | Service architecture, DTOs, validation, errors | Existing REST contracts | Java unit/API tests and frontend compatibility |
| 2E | Pagination, filters, customer history, OpenAPI | Service layer and DTOs | API tests and generated OpenAPI endpoint |
| 2F | Configuration and security preparation | Deployment profile design | Profile/config tests; authentication kept out unless safely integrated |
| 3 | ML reliability and evaluation | Stable online/offline feature contract | Reproducible metrics on synthetic data; no model replacement without evidence |
| 4 | Kafka processing | Stable transaction API and deployment environment | Producer/consumer integration tests |
| 5 | Redis feature caching | Stable feature calculation and invalidation rules | Cache integration tests |
| 6 | RAG and historical-case retrieval | pgvector schema, embeddings and data policy | Retrieval tests with traceable sources |
| 7 | Investigator AI agent | RAG and approved backend tools | Tool and failure tests; human approval for consequential actions |
| 8 | Frontend investigation experience | Stable APIs | Frontend tests and production build |
| 9 | Authentication/authorization | Identity and role requirements | Security tests; no public exposure of sensitive data |
| 10 | Complete local Docker environment | Service health checks and external config | Clean local startup and integration tests |
| 11 | Testing and security hardening | Implemented services | Java, Python, frontend and integration suites |
| 12 | Monitoring | Stable deployment topology | Health, metrics and safe logging checks |
| 13 | AWS and CI/CD | Credentials, cost approval, deployable containers | CI verification; AWS deployment requires explicit authorization |
| 14 | Documentation and final delivery | Verified implementation only | Documentation checked against actual behavior |

## Important risks

- Existing database data may contain duplicate fraud cases; V1 is designed to fail safely if it does.
- Docker Desktop is currently unavailable, so PostgreSQL state and migrations cannot be verified here.
- Maven wrapper commands have hung without output; dependency resolution and Java test status are unknown.
- Python dependencies are incomplete in `requirements.txt`; a clean ML environment cannot currently be assumed.
- Synthetic model performance is not evidence of real-world fraud performance.
- ML, case, security and API changes need backward-compatible contracts or coordinated frontend updates.

## External requirements and blockers

- Start Docker Desktop and provide an available PostgreSQL container/database before migration verification.
- Make the Java/Maven wrapper able to resolve required dependencies; do not claim Java tests pass until observed.
- LLM provider credentials, AWS account access and deployment authorization are not available and are not assumed.
- No paid cloud resource will be created by this plan.

## Completion rule

Mark a feature verified only after its implementation and relevant test/integration run both succeed. Keep unverified integrations and failed checks in `PROJECT_STATUS.md`.
