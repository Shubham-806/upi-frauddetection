package com.upifraud.platform.risk;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import com.upifraud.platform.config.ResourceNotFoundException;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import com.upifraud.platform.case_management.FraudCaseService;
import com.upifraud.platform.customer.Customer;
import com.upifraud.platform.customer.CustomerRepository;
import com.upifraud.platform.ml.MlClient;
import com.upifraud.platform.ml.MlPredictionRequest;
import com.upifraud.platform.ml.MlPredictionResponse;
import com.upifraud.platform.transaction.BehaviorFeatureCalculator;
import com.upifraud.platform.transaction.Transaction;
import com.upifraud.platform.transaction.TransactionRepository;

@Service
public class RiskAssessmentService {
    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;
    private final RiskAssessmentRepository riskAssessmentRepository;
    private final FraudCaseService fraudCaseService;
    private final MlClient mlClient;
    private final JsonMapper objectMapper;

    public RiskAssessmentService(
            TransactionRepository transactionRepository,
            CustomerRepository customerRepository,
            RiskAssessmentRepository riskAssessmentRepository,
            FraudCaseService fraudCaseService,
            MlClient mlClient,
            JsonMapper objectMapper) {
        this.transactionRepository = transactionRepository;
        this.customerRepository = customerRepository;
        this.riskAssessmentRepository = riskAssessmentRepository;
        this.fraudCaseService = fraudCaseService;
        this.mlClient = mlClient;
        this.objectMapper = objectMapper;
    }

    public RiskAssessmentResult getLatestOrAssess(String transactionId) {
        return riskAssessmentRepository
                .findTopByTransactionIdOrderByCreatedAtDescAssessmentIdDesc(transactionId)
                .map(assessment -> toResult(assessment, "CACHED"))
                .orElseGet(() -> assessAndStore(transactionId, null, "FRESH"));
    }

    public RiskAssessmentResult reassess(String transactionId, String reason) {
        String normalizedReason = reason == null || reason.isBlank() ? null : reason.trim();
        return assessAndStore(transactionId, normalizedReason, "REASSESSMENT");
    }

    private RiskAssessmentResult assessAndStore(
            String transactionId, String reason, String source) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + transactionId));
        Customer customer = customerRepository.findById(transaction.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found: " + transaction.getCustomerId()));
        LocalDateTime timestamp = transaction.getTimestamp();
        List<Transaction> history = transactionRepository
                .findByCustomerIdAndTimestampBeforeOrderByTimestampDesc(
                        transaction.getCustomerId(), timestamp);
        BehaviorFeatureCalculator.Features features = BehaviorFeatureCalculator.calculate(
                transaction.getAmount().doubleValue(),
                customer.getAvgTransactionAmount() == null
                        ? null : customer.getAvgTransactionAmount().doubleValue(),
                transaction.getDeviceId(), transaction.getBeneficiaryId(), timestamp, history);

        MlPredictionRequest request = new MlPredictionRequest();
        request.setAmount(transaction.getAmount().doubleValue());
        request.setAmount_ratio(features.amountRatio());
        request.setNew_device_calculated(features.newDevice());
        request.setNew_beneficiary_calculated(features.newBeneficiary());
        request.setTransactions_last_1h_calculated((int) features.transactionsLast1h());
        request.setTransactions_last_24h_calculated((int) features.transactionsLast24h());
        request.setFailed_attempts(transaction.getFailedAttempts() == null
                ? 0 : transaction.getFailedAttempts());
        request.setHour(timestamp.getHour());
        request.setIs_night(timestamp.getHour() < 6 || timestamp.getHour() >= 23 ? 1 : 0);
        request.setTime_since_last_transaction_minutes(features.timeSinceLastTransactionMinutes());
        request.setBeneficiary_transaction_count((int) features.beneficiaryTransactionCount());

        boolean locationChanged = !history.isEmpty()
                && transaction.getCity() != null
                && history.get(0).getCity() != null
                && !transaction.getCity().equalsIgnoreCase(history.get(0).getCity());
        request.setLocation_changed_calculated(locationChanged ? 1 : 0);

        // Persist only after a valid prediction is returned. ML failures cannot
        // create an assessment or be mistaken for a cached/fresh successful result.
        MlPredictionResponse prediction = mlClient.predict(request);
        RiskAssessment assessment = new RiskAssessment();
        assessment.setTransactionId(transactionId);
        assessment.setFraudProbability(BigDecimal.valueOf(prediction.getFraud_probability()));
        assessment.setRiskScore(prediction.getRisk_score());
        assessment.setRiskLevel(prediction.getRisk_level());
        assessment.setReasons(writeReasons(prediction.getReasons()));
        assessment.setCreatedAt(LocalDateTime.now());
        assessment.setReassessmentReason(reason);
        RiskAssessment saved = riskAssessmentRepository.save(assessment);

        if ("HIGH".equals(prediction.getRisk_level())) {
            fraudCaseService.createIfAbsent(transactionId, "HIGH");
        }
        return toResult(saved, source);
    }

    private String writeReasons(List<String> reasons) {
        try {
            return objectMapper.writeValueAsString(reasons == null ? List.of() : reasons);
        } catch (JacksonException exception) {
            throw new IllegalStateException("Could not serialize risk reasons", exception);
        }
    }

    private RiskAssessmentResult toResult(RiskAssessment assessment, String source) {
        try {
            List<String> reasons = objectMapper.readValue(
                    assessment.getReasons() == null ? "[]" : assessment.getReasons(),
                    new TypeReference<>() {});
            return new RiskAssessmentResult(
                    assessment.getFraudProbability() == null
                            ? 0 : assessment.getFraudProbability().doubleValue(),
                    assessment.getRiskScore() == null ? 0 : assessment.getRiskScore(),
                    assessment.getRiskLevel(), reasons, assessment.getAssessmentId(),
                    assessment.getCreatedAt(), source, assessment.getReassessmentReason());
        } catch (JacksonException exception) {
            throw new IllegalStateException("Stored risk reasons are invalid", exception);
        }
    }
}
