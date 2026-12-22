package com.upifraud.platform.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransactionRepository
        extends JpaRepository<Transaction, String> {

    @Query("""
        SELECT t FROM Transaction t
        WHERE (:search = '' OR LOWER(t.transactionId) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(t.customerId) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:fraud IS NULL OR t.fraud = :fraud)
          AND (:riskLevel IS NULL OR EXISTS (
              SELECT assessment FROM RiskAssessment assessment
              WHERE assessment.transactionId = t.transactionId
                AND assessment.riskLevel = :riskLevel
                AND assessment.assessmentId = (
                    SELECT MAX(latest.assessmentId) FROM RiskAssessment latest
                    WHERE latest.transactionId = t.transactionId
                )
          ))
    """)
    Page<Transaction> searchTransactions(
            @Param("search") String search,
            @Param("fraud") Boolean fraud,
            @Param("riskLevel") String riskLevel,
            Pageable pageable);

    Page<Transaction> findByCustomerId(String customerId, Pageable pageable);

    long countByFraudTrue();

    long countByFraudFalse();

    List<Transaction> findByCustomerIdAndTimestampBeforeOrderByTimestampDesc(
            String customerId,
            LocalDateTime timestamp
    );

    @Query("""
        SELECT COUNT(t)
        FROM Transaction t
        WHERE t.customerId = :customerId
        AND t.timestamp >= :start
        AND t.timestamp < :end
    """)
    long countTransactionsBetween(
            @Param("customerId") String customerId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    long countByCustomerIdAndBeneficiaryId(
            String customerId,
            String beneficiaryId
    );
}
