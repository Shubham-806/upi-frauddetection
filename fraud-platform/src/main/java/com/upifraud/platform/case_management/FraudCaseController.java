package com.upifraud.platform.case_management;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cases")
public class FraudCaseController {
    private final FraudCaseService service;

    public FraudCaseController(FraudCaseService service) {
        this.service = service;
    }

    @GetMapping
    public List<FraudCaseResponse> getCases() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public FraudCaseResponse getCase(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public FraudCaseResponse updateCase(
            @PathVariable Long id,
            @Valid @RequestBody FraudCaseUpdateRequest request) {
        return service.update(id, request);
    }

    @GetMapping("/{id}/audit")
    public List<InvestigationAuditEvent> getAuditHistory(@PathVariable Long id) {
        return service.auditHistory(id);
    }
}
