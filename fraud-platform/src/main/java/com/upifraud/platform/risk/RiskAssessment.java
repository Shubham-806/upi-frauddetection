package com.upifraud.platform.risk;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "risk_assessments")
@Getter
@Setter
public class RiskAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "assessment_id")
    private Long assessmentId;

    @Column(name = "transaction_id", nullable = false)
    private String transactionId;

    @Column(name = "fraud_probability")
    private BigDecimal fraudProbability;

    @Column(name = "risk_score")
    private Integer riskScore;

    @Column(name = "risk_level")
    private String riskLevel;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String reasons;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "reassessment_reason", length = 500)
    private String reassessmentReason;
}
