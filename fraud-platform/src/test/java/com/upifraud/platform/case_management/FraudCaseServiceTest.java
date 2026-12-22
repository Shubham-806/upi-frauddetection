package com.upifraud.platform.case_management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import com.upifraud.platform.config.InvalidCaseTransitionException;
import com.upifraud.platform.config.UnprocessableRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FraudCaseServiceTest {
    @Mock FraudCaseRepository cases;
    @Mock InvestigationAuditRepository audit;
    private FraudCaseService service;

    @BeforeEach
    void setUp() {
        service = new FraudCaseService(cases, audit);
    }

    @Test
    void validResolutionStoresCaseAndAuditEvents() {
        FraudCase fraudCase = fraudCase("UNDER_REVIEW", "PENDING");
        when(cases.findById(7L)).thenReturn(Optional.of(fraudCase));
        when(cases.save(any(FraudCase.class))).thenAnswer(call -> call.getArgument(0));

        FraudCaseResponse result = service.update(7L,
                new FraudCaseUpdateRequest("RESOLVED", "HIGH", "investigator-1",
                        "Reviewed indicators", "CONFIRMED_FRAUD"));

        assertEquals("RESOLVED", result.status());
        assertEquals("CONFIRMED_FRAUD", result.decision());
        verify(audit, org.mockito.Mockito.atLeast(3)).save(any(InvestigationAuditEvent.class));
    }

    @Test
    void invalidDecisionCombinationIsRejected() {
        FraudCase fraudCase = fraudCase("OPEN", "PENDING");
        when(cases.findById(7L)).thenReturn(Optional.of(fraudCase));

        assertThrows(UnprocessableRequestException.class, () -> service.update(7L,
                new FraudCaseUpdateRequest("UNDER_REVIEW", "MEDIUM", null, null, "FALSE_POSITIVE")));
        verify(cases, never()).save(any());
    }

    @Test
    void resolvedCaseCannotBeReopened() {
        FraudCase fraudCase = fraudCase("RESOLVED", "FALSE_POSITIVE");
        when(cases.findById(7L)).thenReturn(Optional.of(fraudCase));

        assertThrows(InvalidCaseTransitionException.class, () -> service.update(7L,
                new FraudCaseUpdateRequest("OPEN", "MEDIUM", null, null, "PENDING")));
        verify(cases, never()).save(any());
    }

    @Test
    void resolvedDecisionCannotBeReplaced() {
        FraudCase fraudCase = fraudCase("RESOLVED", "CONFIRMED_FRAUD");
        when(cases.findById(7L)).thenReturn(Optional.of(fraudCase));

        assertThrows(InvalidCaseTransitionException.class,
                () -> service.update(7L,
                        new FraudCaseUpdateRequest("RESOLVED", "HIGH", null, null, "FALSE_POSITIVE")));
        verify(cases, never()).save(any());
    }

    @Test
    void caseCreationUsesConflictSafeInsertAndAuditsOnlyNewCase() {
        FraudCase fraudCase = fraudCase("OPEN", "PENDING");
        when(cases.insertIfAbsent("TX1", "HIGH")).thenReturn(1);
        when(cases.findByTransactionId("TX1")).thenReturn(Optional.of(fraudCase));

        service.createIfAbsent("TX1", "HIGH");

        verify(audit).save(any(InvestigationAuditEvent.class));
    }

    private static FraudCase fraudCase(String status, String decision) {
        FraudCase fraudCase = new FraudCase();
        fraudCase.setCaseId(7L);
        fraudCase.setTransactionId("TX1");
        fraudCase.setStatus(status);
        fraudCase.setPriority("MEDIUM");
        fraudCase.setDecision(decision);
        fraudCase.setCreatedAt(LocalDateTime.now());
        fraudCase.setUpdatedAt(LocalDateTime.now());
        return fraudCase;
    }
}
