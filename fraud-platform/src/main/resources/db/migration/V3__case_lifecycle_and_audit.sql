ALTER TABLE fraud_cases
    ADD CONSTRAINT ck_fraud_cases_status
        CHECK (status IN ('OPEN', 'UNDER_REVIEW', 'RESOLVED')) NOT VALID,
    ADD CONSTRAINT ck_fraud_cases_priority
        CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')) NOT VALID,
    ADD CONSTRAINT ck_fraud_cases_decision
        CHECK (decision IS NULL OR decision IN ('PENDING', 'CONFIRMED_FRAUD', 'FALSE_POSITIVE')) NOT VALID,
    ADD CONSTRAINT ck_fraud_cases_status_decision
        CHECK (
            decision IS NOT NULL
            AND (
                (status = 'RESOLVED' AND decision IN ('CONFIRMED_FRAUD', 'FALSE_POSITIVE'))
                OR (status <> 'RESOLVED' AND decision = 'PENDING')
            )
        ) NOT VALID;

ALTER TABLE fraud_cases VALIDATE CONSTRAINT ck_fraud_cases_status;
ALTER TABLE fraud_cases VALIDATE CONSTRAINT ck_fraud_cases_priority;
ALTER TABLE fraud_cases VALIDATE CONSTRAINT ck_fraud_cases_decision;
ALTER TABLE fraud_cases VALIDATE CONSTRAINT ck_fraud_cases_status_decision;

CREATE INDEX IF NOT EXISTS idx_fraud_cases_status ON fraud_cases(status);
CREATE INDEX IF NOT EXISTS idx_fraud_cases_priority ON fraud_cases(priority);

CREATE TABLE investigation_audit_events (
    event_id BIGSERIAL PRIMARY KEY,
    case_id BIGINT NOT NULL REFERENCES fraud_cases(case_id),
    action_type VARCHAR(40) NOT NULL,
    previous_value TEXT,
    new_value TEXT,
    investigator_identifier VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_investigation_audit_case_time
    ON investigation_audit_events(case_id, created_at, event_id);
