# Project Instructions — UPI Fraud Investigation Platform

## 1. Project Goal

Build a production-oriented, AI-assisted UPI Fraud Detection and Investigation Platform.

The platform combines:
- Behavioral fraud detection using machine learning.
- Java Spring Boot backend.
- Python FastAPI ML service.
- PostgreSQL and pgvector.
- React and TypeScript investigator dashboard.
- AI-powered investigation using RAG and tool-calling agents.
- Event-driven processing using Kafka.
- Low-latency behavioral caching using Redis.
- Docker, AWS and CI/CD.

The objective is to build a complete, working engineering project, not just a prototype or architecture diagram.

## 2. Existing Technology Stack

- Java 21+
- Spring Boot
- Maven
- Python
- FastAPI
- Pandas
- Scikit-learn
- XGBoost
- PostgreSQL
- pgvector
- React
- TypeScript
- Vite
- Docker

Kafka, Redis, RAG, AI agents, AWS and CI/CD are planned capabilities. Verify their actual implementation before treating them as complete.

## 3. Existing Project Context

The repository already contains:

- Synthetic UPI dataset generator.
- Customer, device, beneficiary and merchant datasets.
- Transaction behavioral feature engineering.
- XGBoost fraud detection model.
- FastAPI prediction service.
- Java Spring Boot backend.
- PostgreSQL database and schema.
- Transaction APIs.
- Risk assessment APIs.
- ML integration through HTTP.
- Fraud case management.
- React investigator dashboard.
- Search and transaction filters.
- Fraud/normal and risk-level filtering.
- Risk explanation display.
- Investigator case workflow.

Previously recorded dataset size: 10,732 transactions.

Previously recorded synthetic holdout ROC-AUC: 0.9907.

Verify these values against the actual files and model before using them in documentation.

## 4. Important Engineering Rules

1. Inspect the existing codebase before making changes.
2. Never rebuild working functionality unnecessarily.
3. Never delete existing files or data without approval.
4. Never overwrite configuration without understanding its purpose.
5. Follow Controller → Service → Repository architecture in Spring Boot.
6. Keep ML logic in Python and core business orchestration in Java.
7. Use DTOs for API communication.
8. Follow proper exception handling and validation.
9. Use environment variables for secrets and configuration.
10. Maintain backward compatibility with existing APIs unless explicitly approved.
11. Do not introduce unnecessary dependencies.
12. Do not claim an integration is complete unless it is implemented and tested.
13. Do not generate fake metrics or fabricate test results.
14. Do not expose sensitive information in logs.
15. Keep synthetic data clearly distinguished from real financial data.

## 5. Development Workflow

For every task:

1. Explain the objective.
2. Inspect the relevant existing files.
3. Identify dependencies and potential breaking changes.
4. Propose a small implementation plan.
5. Implement the feature.
6. Run appropriate tests and builds.
7. Explain the changes and affected files.
8. Report any remaining issues.

Do not make large unrelated changes in a single task.

Do not silently skip failed tests.

## 6. Working With the Developer

The developer is learning backend engineering, fintech and AI engineering.

Use:
- Clear, beginner-friendly explanations.
- Practical engineering reasoning.
- Complete code where necessary.
- Exact file paths.
- Commands for Windows PowerShell when relevant.

Explain WHY an architectural decision is being made.

Avoid overwhelming explanations and unnecessary abstractions.

## 7. Project Roadmap

Complete the project in this order:

Phase 1: Audit and stabilize the existing application.

Phase 2: Refactor Spring Boot into clean service-oriented architecture.

Phase 3: Build customer history, related transactions and investigation timeline.

Phase 4: Implement RAG using PostgreSQL pgvector.

Phase 5: Build a tool-using AI investigation agent.

Phase 6: Integrate Kafka for asynchronous transaction processing.

Phase 7: Integrate Redis for behavioral feature caching.

Phase 8: Implement unit, integration and frontend tests.

Phase 9: Complete Docker Compose for the entire application.

Phase 10: Deploy to AWS.

Phase 11: Implement GitHub Actions CI/CD.

Phase 12: Add monitoring, logging and observability.

Phase 13: Finalize technical documentation, screenshots and resume metrics.

## 8. Definition of Done

A feature is complete only when:

- Its implementation exists in the repository.
- It integrates with the existing architecture.
- Relevant tests pass.
- Its behavior is verified.
- Its documentation is updated where necessary.

Do not mark planned functionality as implemented.

## 9. Current Priority

Start by auditing the entire repository.

Do not immediately modify code.

Identify:
- Existing working functionality.
- Missing functionality.
- Compilation errors.
- Runtime errors.
- Incomplete integrations.
- Architectural problems.
- README inaccuracies.
- Existing tests and test coverage.

Then propose the highest-priority next implementation task.

Wait for developer approval before starting major refactoring or adding infrastructure.