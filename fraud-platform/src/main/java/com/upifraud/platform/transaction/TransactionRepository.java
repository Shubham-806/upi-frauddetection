package com.upifraud.platform.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository
        extends JpaRepository<Transaction, String> {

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