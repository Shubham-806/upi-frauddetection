package com.upifraud.platform.case_management;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.upifraud.platform.config.ResourceNotFoundException;
import com.upifraud.platform.config.InvalidCaseTransitionException;
import com.upifraud.platform.config.UnprocessableRequestException;

@Service
public class FraudCaseService {
    private final FraudCaseRepository caseRepository;
    private final InvestigationAuditRepository auditRepository;

    public FraudCaseService(FraudCaseRepository caseRepository,
            InvestigationAuditRepository auditRepository) {
        this.caseRepository = caseRepository;
        this.auditRepository = auditRepository;
    }

    public List<FraudCaseResponse> findAll() {
        return caseRepository.findAll().stream().map(FraudCaseResponse::from).toList();
    }

    public FraudCaseResponse findById(Long caseId) {
        return FraudCaseResponse.from(getCase(caseId));
    }

    @Transactional
    public FraudCaseResponse update(Long caseId, FraudCaseUpdateRequest request) {
        validateValues(request);
        FraudCase existing = getCase(caseId);
        validateTransition(existing.getStatus(), request.status());
        validateDecisionCombination(request.status(), request.decision());
        if ("RESOLVED".equals(existing.getStatus())
                && !java.util.Objects.equals(existing.getDecision(), request.decision())) {
            throw new InvalidCaseTransitionException("A resolved case decision is immutable");
        }
        String actor = request.assignedTo() != null
                ? request.assignedTo() : existing.getAssignedTo();

        recordIfChanged(existing, "INVESTIGATOR_ASSIGNED",
                existing.getAssignedTo(), request.assignedTo(), actor);
        recordIfChanged(existing, "PRIORITY_CHANGED",
                existing.getPriority(), request.priority(), actor);
        recordIfChanged(existing, "NOTES_UPDATED",
                existing.getInvestigatorNotes(), request.investigatorNotes(), actor);

        if (!existing.getStatus().equals(request.status())) {
            String action = "UNDER_REVIEW".equals(request.status())
                    ? "INVESTIGATION_STARTED" : "CASE_RESOLVED";
            record(existing.getCaseId(), action, existing.getStatus(), request.status(), actor);
        }
        if (!java.util.Objects.equals(existing.getDecision(), request.decision())) {
            String action = switch (request.decision()) {
                case "CONFIRMED_FRAUD" -> "FRAUD_CONFIRMED";
                case "FALSE_POSITIVE" -> "FALSE_POSITIVE_CONFIRMED";
                default -> "DECISION_UPDATED";
            };
            record(existing.getCaseId(), action, existing.getDecision(), request.decision(), actor);
        }

        existing.setStatus(request.status());
        existing.setPriority(request.priority());
        existing.setAssignedTo(request.assignedTo());
        existing.setInvestigatorNotes(request.investigatorNotes());
        existing.setDecision(request.decision());
        existing.setUpdatedAt(LocalDateTime.now());
        return FraudCaseResponse.from(caseRepository.save(existing));
    }

    @Transactional
    public FraudCaseResponse createIfAbsent(String transactionId, String priority) {
        int inserted = caseRepository.insertIfAbsent(transactionId, priority);
        FraudCase fraudCase = caseRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new IllegalStateException("Case insert did not produce a case"));
        if (inserted == 1) {
            record(fraudCase.getCaseId(), "CASE_CREATED", null, "OPEN", "system");
        }
        return FraudCaseResponse.from(fraudCase);
    }

    public List<InvestigationAuditEvent> auditHistory(Long caseId) {
        getCase(caseId);
        return auditRepository.findByCaseIdOrderByCreatedAtAscEventIdAsc(caseId);
    }

    private FraudCase getCase(Long caseId) {
        return caseRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("Fraud case not found: " + caseId));
    }

    private void validateValues(FraudCaseUpdateRequest request) {
        if (!List.of("OPEN", "UNDER_REVIEW", "RESOLVED").contains(request.status())) {
            throw new IllegalArgumentException("Unsupported case status");
        }
        if (!List.of("LOW", "MEDIUM", "HIGH").contains(request.priority())) {
            throw new IllegalArgumentException("Unsupported case priority");
        }
        if (!List.of("PENDING", "CONFIRMED_FRAUD", "FALSE_POSITIVE").contains(request.decision())) {
            throw new IllegalArgumentException("Unsupported case decision");
        }
    }

    private void validateTransition(String current, String target) {
        if (current.equals(target)) return;
        boolean allowed = ("OPEN".equals(current) && "UNDER_REVIEW".equals(target))
                || ("OPEN".equals(current) && "RESOLVED".equals(target))
                || ("UNDER_REVIEW".equals(current) && "RESOLVED".equals(target));
        if (!allowed) {
            throw new InvalidCaseTransitionException("Invalid case status transition: " + current + " -> " + target);
        }
    }

    private void validateDecisionCombination(String status, String decision) {
        boolean valid = "RESOLVED".equals(status)
                ? List.of("CONFIRMED_FRAUD", "FALSE_POSITIVE").contains(decision)
                : "PENDING".equals(decision);
        if (!valid) {
            throw new UnprocessableRequestException("Decision is not valid for case status " + status);
        }
    }

    private void recordIfChanged(FraudCase fraudCase, String action,
            String previous, String next, String actor) {
        if (!java.util.Objects.equals(previous, next)) {
            record(fraudCase.getCaseId(), action, previous, next, actor);
        }
    }

    private void record(Long caseId, String action, String previous, String next, String actor) {
        InvestigationAuditEvent event = new InvestigationAuditEvent();
        event.setCaseId(caseId);
        event.setActionType(action);
        event.setPreviousValue(previous);
        event.setNewValue(next);
        event.setInvestigatorIdentifier(actor);
        event.setCreatedAt(LocalDateTime.now());
        auditRepository.save(event);
    }
}
