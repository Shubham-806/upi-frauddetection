# AI-Assisted UPI Fraud Investigation Platform

An existing portfolio project for synthetic UPI transaction monitoring, behavioral risk scoring and investigator case workflows. The dataset is synthetic; model evaluation on it does not demonstrate real-world fraud detection performance.

## Current architecture

```text
React + TypeScript + Vite -> Spring Boot REST API -> PostgreSQL
                                      |
                                      +-> Python FastAPI -> XGBoost model
```

The backend owns transaction history, assessment persistence and case orchestration. The Python service owns ML inference and risk explanations. Current architecture and verified/pending integrations are documented in [docs/architecture.md](docs/architecture.md) and [PROJECT_STATUS.md](PROJECT_STATUS.md).

## Repository layout

- `frontend/` — React, TypeScript and Vite investigator dashboard.
- `fraud-platform/` — Spring Boot application, JPA entities, REST endpoints and Flyway migrations.
- `data_generator/` — synthetic data generator, feature engineering, model code and FastAPI service.
- `database/schema.sql` — initial PostgreSQL schema for a fresh database.
- `docker-compose.yml` — PostgreSQL service definition.

## APIs

Risk lifecycle request/response examples and endpoint details are in [docs/api.md](docs/api.md). Existing transaction, case and risk-assessment endpoints remain available. Swagger/OpenAPI has not yet been added.

## Local development

Prerequisites: Java 21+, Node/npm, Python, Docker Desktop, and PostgreSQL. Flyway is configured to apply the guarded schema migrations when Spring Boot starts; verify migration output and resolve any reported existing-row conflicts without deleting data.

```powershell
# PostgreSQL
docker compose up -d postgres

# Backend
Set-Location fraud-platform
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run

# Frontend (separate terminal)
Set-Location frontend
npm ci
npm run dev

# Python ML service (install required packages in a virtual environment first)
Set-Location data_generator
python -m uvicorn ml_api:app --host 127.0.0.1 --port 8000
```

The checked-in Python `requirements.txt` still needs dependency completeness review. The backend reads database, ML URL, timeout and CORS settings from environment variables. The `prod` Spring profile requires deployment-provided database and ML settings; local defaults are development-only.

For local Compose environment values, copy `.env.example` to `.env` and edit the values for your machine. Those sample credentials are development-only. For the backend production profile, provide `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `ML_SERVICE_URL` and `APP_CORS_ALLOWED_ORIGINS` through the deployment environment.

## Checks

```powershell
Set-Location frontend
npm run build

Set-Location ..\data_generator
python -m unittest test_behavior_feature_calculator.py -v

Set-Location ..\fraud-platform
.\mvnw.cmd test
```

Only results recorded in [PROJECT_STATUS.md](PROJECT_STATUS.md) should be treated as verified. No Kafka, Redis, pgvector RAG, AI agent, authentication, AWS deployment or CI/CD integration is claimed as operational at this stage.
