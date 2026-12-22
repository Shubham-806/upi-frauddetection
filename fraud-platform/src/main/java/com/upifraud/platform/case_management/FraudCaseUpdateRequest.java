package com.upifraud.platform.case_management;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FraudCaseUpdateRequest(
        @NotBlank @Size(max = 30) String status,
        @NotBlank @Size(max = 20) String priority,
        @Size(max = 100) String assignedTo,
        @Size(max = 4000) String investigatorNotes,
        @NotBlank @Size(max = 30) String decision) {
}
