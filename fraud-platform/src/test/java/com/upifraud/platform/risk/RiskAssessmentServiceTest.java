package com.upifraud.platform.risk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import tools.jackson.databind.json.JsonMapper;
import com.upifraud.platform.case_management.FraudCaseService;
import com.upifraud.platform.customer.Customer;
import com.upifraud.platform.customer.CustomerRepository;
import com.upifraud.platform.ml.MlClient;
import com.upifraud.platform.ml.MlPredictionResponse;
import com.upifraud.platform.ml.MlServiceUnavailableException;
import com.upifraud.platform.transaction.Transaction;
import com.upifraud.platform.transaction.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RiskAssessmentServiceTest {
    @Mock TransactionRepository transactions;
    @Mock CustomerRepository customers;
    @Mock RiskAssessmentRepository assessments;
    @Mock FraudCaseService cases;
    @Mock MlClient mlClient;
    private RiskAssessmentService service;

    @BeforeEach
    void setUp() {
        service = new RiskAssessmentService(
                transactions, customers, assessments, cases, mlClient, JsonMapper.builder().build());
    }

    @Test
    void getReturnsCachedAssessmentWithoutCallingMl() {
        RiskAssessment saved = assessment(9L, "[\"stored reason\"]");
        when(assessments.findTopByTransactionIdOrderByCreatedAtDescAssessmentIdDesc("TX1"))
                .thenReturn(Optional.of(saved));

        RiskAssessmentResult result = service.getLatestOrAssess("TX1");

        assertEquals("CACHED", result.assessmentSource());
        assertEquals(9L, result.assessmentId());
        assertEquals(List.of("stored reason"), result.reasons());
        verify(mlClient, never()).predict(any());
    }

    @Test
    void firstGetRunsPredictionAndStoresFreshAssessment() {
        when(assessments.findTopByTransactionIdOrderByCreatedAtDescAssessmentIdDesc("TX1"))
                .thenReturn(Optional.empty());
        arrangePrediction("LOW");

        RiskAssessmentResult result = service.getLatestOrAssess("TX1");

        assertEquals("FRESH", result.assessmentSource());
        verify(mlClient).predict(any());
        verify(assessments).save(any(RiskAssessment.class));
    }

    @Test
    void explicitReassessmentStoresReasonAndKeepsHistory() {
        arrangePrediction("LOW");

        RiskAssessmentResult result = service.reassess("TX1", "  new evidence  ");

        assertEquals("REASSESSMENT", result.assessmentSource());
        assertEquals("new evidence", result.reassessmentReason());
        verify(assessments).save(any(RiskAssessment.class));
    }

    @Test
    void mlFailureDoesNotStoreAnAssessment() {
        arrangeTransactionAndCustomer();
        when(mlClient.predict(any())).thenThrow(
                new MlServiceUnavailableException("offline", new RuntimeException()));

        assertThrows(MlServiceUnavailableException.class, () -> service.reassess("TX1", null));
        verify(assessments, never()).save(any());
    }

    private void arrangePrediction(String riskLevel) {
        arrangeTransactionAndCustomer();
        MlPredictionResponse prediction = new MlPredictionResponse();
        prediction.setFraud_probability(0.12);
        prediction.setRisk_score(12);
        prediction.setRisk_level(riskLevel);
        prediction.setReasons(List.of("normal test signal"));
        when(mlClient.predict(any())).thenReturn(prediction);
        when(assessments.save(any(RiskAssessment.class))).thenAnswer(invocation -> {
            RiskAssessment saved = invocation.getArgument(0);
            saved.setAssessmentId(10L);
            return saved;
        });
    }

    private void arrangeTransactionAndCustomer() {
        Transaction transaction = new Transaction();
        transaction.setTransactionId("TX1");
        transaction.setCustomerId("C1");
        transaction.setAmount(new BigDecimal("120.00"));
        transaction.setTimestamp(LocalDateTime.of(2025, 2, 1, 12, 0));
        transaction.setDeviceId("D1");
        transaction.setBeneficiaryId("B1");
        when(transactions.findById("TX1")).thenReturn(Optional.of(transaction));
        when(transactions.findByCustomerIdAndTimestampBeforeOrderByTimestampDesc(
                "C1", transaction.getTimestamp())).thenReturn(List.of());
        Customer customer = new Customer();
        customer.setCustomerId("C1");
        customer.setAvgTransactionAmount(new BigDecimal("100.00"));
        when(customers.findById("C1")).thenReturn(Optional.of(customer));
    }

    private static RiskAssessment assessment(Long id, String reasons) {
        RiskAssessment assessment = new RiskAssessment();
        assessment.setAssessmentId(id);
        assessment.setTransactionId("TX1");
        assessment.setFraudProbability(new BigDecimal("0.12000"));
        assessment.setRiskScore(12);
        assessment.setRiskLevel("LOW");
        assessment.setReasons(reasons);
        assessment.setCreatedAt(LocalDateTime.of(2025, 2, 1, 12, 0));
        return assessment;
    }
}
