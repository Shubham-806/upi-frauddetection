package com.upifraud.platform.case_management;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FraudCaseRepository
        extends JpaRepository<FraudCase, Long> {

    Optional<FraudCase> findByTransactionId(String transactionId);
}