DO $$
BEGIN
    IF EXISTS (
        SELECT transaction_id
        FROM fraud_cases
        GROUP BY transaction_id
        HAVING COUNT(*) > 1
    ) THEN
        RAISE EXCEPTION
            'Cannot enforce one fraud case per transaction: duplicate transaction_id values exist in fraud_cases. Review and resolve those records manually before retrying this migration.';
    END IF;
END;
$$;

CREATE UNIQUE INDEX IF NOT EXISTS uq_fraud_cases_transaction
    ON fraud_cases (transaction_id);
