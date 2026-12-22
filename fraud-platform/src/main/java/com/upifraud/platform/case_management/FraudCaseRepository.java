package com.upifraud.platform.case_management;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface FraudCaseRepository
        extends JpaRepository<FraudCase, Long> {

    Optional<FraudCase> findByTransactionId(String transactionId);

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO fraud_cases (transaction_id, status, priority, decision, created_at, updated_at) "
            + "VALUES (:transactionId, 'OPEN', :priority, 'PENDING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP) "
            + "ON CONFLICT (transaction_id) DO NOTHING", nativeQuery = true)
    int insertIfAbsent(@Param("transactionId") String transactionId,
            @Param("priority") String priority);
}
