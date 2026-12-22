package com.upifraud.platform.risk;

import jakarta.validation.constraints.Size;

public record ReassessmentRequest(
        @Size(max = 500, message = "Reassessment reason must be at most 500 characters")
        String reason) {
}
