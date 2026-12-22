package com.upifraud.platform.risk;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RiskAssessmentRepository
        extends JpaRepository<RiskAssessment, Long> {

    List<RiskAssessment> findByTransactionIdOrderByCreatedAtDescAssessmentIdDesc(
            String transactionId
    );

    Optional<RiskAssessment> findTopByTransactionIdOrderByCreatedAtDescAssessmentIdDesc(
            String transactionId
    );
}
