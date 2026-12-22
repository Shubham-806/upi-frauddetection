# Architecture

## Current data flow

```mermaid
flowchart LR
  UI[React investigator dashboard] -->|HTTP / JSON| API[Spring Boot REST API]
  API -->|JPA| DB[(PostgreSQL)]
  API -->|POST /predict| ML[FastAPI prediction service]
  ML --> MODEL[XGBoost model artifact]
  GEN[Python synthetic data and feature scripts] --> CSV[CSV datasets]
  CSV --> LOADER[PostgreSQL loader]
  LOADER --> DB
```

## Responsibilities

- **React/Vite:** investigator dashboard, filtering, risk display and case actions. It calls Spring Boot directly through Axios.
- **Spring Boot:** REST API and JPA persistence. Risk, case lifecycle and paginated transaction search now have service-layer orchestration; some legacy read endpoints still access repositories directly.
- **FastAPI:** validates the prediction request, loads the existing model through the Python risk engine, and returns risk probability, score, level and reasons.
- **PostgreSQL:** stores customers, devices, beneficiaries, merchants, transactions, risk assessments and fraud cases.
- **Python data scripts:** generate synthetic data, engineer training features and load CSV records.

## Database migration behavior

Flyway is configured to baseline the pre-existing schema at version 0. V1 checks for duplicate `fraud_cases.transaction_id` values, then creates a unique index. V2 adds optional reassessment reason metadata. V3 adds case state constraints and append-only audit storage. Existing incompatible rows cause migration validation to fail; migration code does not delete or update existing case/assessment records. Migrations are not yet verified against a running database.

## Planned integrations

Kafka, Redis, pgvector/RAG, AI agent tools, authentication, Prometheus/Grafana, complete Docker orchestration and AWS deployment are not represented as operational in this architecture until implementation and runtime verification are recorded in `PROJECT_STATUS.md`.
