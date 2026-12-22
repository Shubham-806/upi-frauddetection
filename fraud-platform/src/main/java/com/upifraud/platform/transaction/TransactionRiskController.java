package com.upifraud.platform.transaction;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.upifraud.platform.risk.ReassessmentRequest;
import com.upifraud.platform.risk.RiskAssessmentResult;
import com.upifraud.platform.risk.RiskAssessmentService;

@RestController
@RequestMapping("/api/risk")
public class TransactionRiskController {
    private final RiskAssessmentService riskAssessmentService;

    public TransactionRiskController(RiskAssessmentService riskAssessmentService) {
        this.riskAssessmentService = riskAssessmentService;
    }

    /** Returns the latest saved result, or runs the first assessment when none exists. */
    @GetMapping("/{transactionId}")
    public RiskAssessmentResult getRisk(@PathVariable String transactionId) {
        return riskAssessmentService.getLatestOrAssess(transactionId);
    }

    /** Explicitly runs and stores a new prediction while preserving assessment history. */
    @PostMapping("/{transactionId}/reassess")
    public RiskAssessmentResult reassess(
            @PathVariable String transactionId,
            @Valid @RequestBody(required = false) ReassessmentRequest request) {
        return riskAssessmentService.reassess(
                transactionId, request == null ? null : request.reason());
    }
}
