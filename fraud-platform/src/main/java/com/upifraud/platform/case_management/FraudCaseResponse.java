package com.upifraud.platform.case_management;

import java.time.LocalDateTime;

public record FraudCaseResponse(
        Long caseId,
        String transactionId,
        String status,
        String priority,
        String assignedTo,
        String investigatorNotes,
        String decision,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    static FraudCaseResponse from(FraudCase fraudCase) {
        return new FraudCaseResponse(fraudCase.getCaseId(), fraudCase.getTransactionId(),
                fraudCase.getStatus(), fraudCase.getPriority(), fraudCase.getAssignedTo(),
                fraudCase.getInvestigatorNotes(), fraudCase.getDecision(),
                fraudCase.getCreatedAt(), fraudCase.getUpdatedAt());
    }
}
