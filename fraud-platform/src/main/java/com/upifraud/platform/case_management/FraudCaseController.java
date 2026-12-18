package com.upifraud.platform.case_management;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/cases")
public class FraudCaseController {

    private final FraudCaseRepository repository;

    public FraudCaseController(FraudCaseRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<FraudCase> getCases() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public FraudCase getCase(@PathVariable Long id) {
        return repository.findById(id).orElseThrow();
    }

    @PutMapping("/{id}")
    public FraudCase updateCase(
            @PathVariable Long id,
            @RequestBody FraudCase updatedCase) {

        FraudCase existingCase = repository
                .findById(id)
                .orElseThrow();

        existingCase.setStatus(updatedCase.getStatus());
        existingCase.setPriority(updatedCase.getPriority());
        existingCase.setAssignedTo(updatedCase.getAssignedTo());
        existingCase.setInvestigatorNotes(
                updatedCase.getInvestigatorNotes()
        );
        existingCase.setDecision(updatedCase.getDecision());
        existingCase.setUpdatedAt(LocalDateTime.now());

        return repository.save(existingCase);
    }
}