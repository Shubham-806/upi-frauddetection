CREATE TABLE customers (
    customer_id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INTEGER,
    city VARCHAR(100),
    account_age_days INTEGER,
    avg_transaction_amount DECIMAL(12, 2),
    usual_transaction_count INTEGER
);


CREATE TABLE devices (
    device_id VARCHAR(50) PRIMARY KEY,
    customer_id VARCHAR(50) NOT NULL,
    device_type VARCHAR(50),

    CONSTRAINT fk_device_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
);


CREATE TABLE beneficiaries (
    beneficiary_id VARCHAR(50) PRIMARY KEY,
    customer_id VARCHAR(50) NOT NULL,
    beneficiary_type VARCHAR(50),

    CONSTRAINT fk_beneficiary_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
);


CREATE TABLE merchants (
    merchant_id VARCHAR(50) PRIMARY KEY,
    merchant_category VARCHAR(100),
    city VARCHAR(100)
);


CREATE TABLE transactions (
    transaction_id VARCHAR(50) PRIMARY KEY,
    customer_id VARCHAR(50) NOT NULL,
    device_id VARCHAR(50),
    beneficiary_id VARCHAR(50),
    merchant_id VARCHAR(50),

    amount DECIMAL(12, 2) NOT NULL,
    transaction_type VARCHAR(50),
    city VARCHAR(100),
    timestamp TIMESTAMP NOT NULL,

    failed_attempts INTEGER DEFAULT 0,

    fraud BOOLEAN DEFAULT FALSE,
    fraud_type VARCHAR(50),

    CONSTRAINT fk_transaction_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id),

    CONSTRAINT fk_transaction_device
        FOREIGN KEY (device_id)
        REFERENCES devices(device_id),

    CONSTRAINT fk_transaction_beneficiary
        FOREIGN KEY (beneficiary_id)
        REFERENCES beneficiaries(beneficiary_id),

    CONSTRAINT fk_transaction_merchant
        FOREIGN KEY (merchant_id)
        REFERENCES merchants(merchant_id)
);


CREATE TABLE risk_assessments (
    assessment_id BIGSERIAL PRIMARY KEY,
    transaction_id VARCHAR(50) NOT NULL,

    fraud_probability DECIMAL(6, 5),
    risk_score INTEGER,
    risk_level VARCHAR(20),

    reasons JSONB,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_assessment_transaction
        FOREIGN KEY (transaction_id)
        REFERENCES transactions(transaction_id)
);


CREATE INDEX idx_transactions_customer
ON transactions(customer_id);

CREATE INDEX idx_transactions_timestamp
ON transactions(timestamp);

CREATE INDEX idx_transactions_fraud
ON transactions(fraud);

CREATE INDEX idx_risk_assessments_transaction
ON risk_assessments(transaction_id);
CREATE TABLE fraud_cases (
    case_id BIGSERIAL PRIMARY KEY,

    transaction_id VARCHAR(50) NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',

    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',

    assigned_to VARCHAR(100),

    investigator_notes TEXT,

    decision VARCHAR(30) DEFAULT 'PENDING',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_case_transaction
        FOREIGN KEY (transaction_id)
        REFERENCES transactions(transaction_id)
);
