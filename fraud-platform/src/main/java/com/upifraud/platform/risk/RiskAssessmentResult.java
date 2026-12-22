package com.upifraud.platform.risk;

import java.time.LocalDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

/** API response preserving the ML service's existing snake_case fields. */
public record RiskAssessmentResult(
        @JsonProperty("fraud_probability") double fraudProbability,
        @JsonProperty("risk_score") int riskScore,
        @JsonProperty("risk_level") String riskLevel,
        List<String> reasons,
        @JsonProperty("assessment_id") Long assessmentId,
        @JsonProperty("created_at") LocalDateTime createdAt,
        @JsonProperty("assessment_source") String assessmentSource,
        @JsonProperty("reassessment_reason") String reassessmentReason) {
}
