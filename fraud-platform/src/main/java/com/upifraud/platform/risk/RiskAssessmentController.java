package com.upifraud.platform.risk;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/risk-assessments")
public class RiskAssessmentController {

    private final RiskAssessmentRepository repository;

    public RiskAssessmentController(RiskAssessmentRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<RiskAssessment> getAllAssessments() {
        return repository.findAll();
    }

    @GetMapping("/transaction/{transactionId}")
    public List<RiskAssessment> getByTransaction(
            @PathVariable String transactionId) {

        return repository.findByTransactionIdOrderByCreatedAtDescAssessmentIdDesc(
                transactionId
        );
    }
}
