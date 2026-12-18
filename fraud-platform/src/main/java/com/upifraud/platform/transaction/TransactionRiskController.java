package com.upifraud.platform.transaction;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.upifraud.platform.case_management.FraudCase;
import com.upifraud.platform.case_management.FraudCaseRepository;
import com.upifraud.platform.customer.Customer;
import com.upifraud.platform.customer.CustomerRepository;
import com.upifraud.platform.ml.MlClient;
import com.upifraud.platform.ml.MlPredictionRequest;
import com.upifraud.platform.ml.MlPredictionResponse;
import com.upifraud.platform.risk.RiskAssessment;
import com.upifraud.platform.risk.RiskAssessmentRepository;
@RestController
@RequestMapping("/api/risk")
public class TransactionRiskController {

    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;
    private final MlClient mlClient;
    private final RiskAssessmentRepository riskAssessmentRepository;
    private final FraudCaseRepository fraudCaseRepository;
    public TransactionRiskController(
        TransactionRepository transactionRepository,
        CustomerRepository customerRepository,
        MlClient mlClient,
        RiskAssessmentRepository riskAssessmentRepository,
        FraudCaseRepository fraudCaseRepository) {

    this.transactionRepository = transactionRepository;
    this.customerRepository = customerRepository;
    this.mlClient = mlClient;
    this.riskAssessmentRepository = riskAssessmentRepository;
    this.fraudCaseRepository = fraudCaseRepository;
}
    @GetMapping("/{transactionId}")
    public MlPredictionResponse assessRisk(
            @PathVariable String transactionId) {

        // 1. Get transaction
        Transaction transaction = transactionRepository
                .findById(transactionId)
                .orElseThrow();

        // 2. Get customer
        Customer customer = customerRepository
                .findById(transaction.getCustomerId())
                .orElseThrow();

        LocalDateTime timestamp = transaction.getTimestamp();

        // 3. Customer's previous transactions
        List<Transaction> previousTransactions =
                transactionRepository
                        .findByCustomerIdAndTimestampBeforeOrderByTimestampDesc(
                                transaction.getCustomerId(),
                                timestamp
                        );

        // 4. Amount ratio
        double avgAmount = customer.getAvgTransactionAmount().doubleValue();

        double amountRatio =
                avgAmount > 0
                        ? transaction.getAmount().doubleValue() / avgAmount
                        : 1.0;

        // 5. Transactions in last 1 hour
        long transactionsLast1h =
                transactionRepository.countTransactionsBetween(
                        transaction.getCustomerId(),
                        timestamp.minusHours(1),
                        timestamp
                );

        // 6. Transactions in last 24 hours
        long transactionsLast24h =
                transactionRepository.countTransactionsBetween(
                        transaction.getCustomerId(),
                        timestamp.minusHours(24),
                        timestamp
                );

        // 7. Time since previous transaction
        double timeSinceLastTransaction = 180;

        if (!previousTransactions.isEmpty()) {

            LocalDateTime previousTimestamp =
                    previousTransactions.get(0).getTimestamp();

            timeSinceLastTransaction =
                    java.time.Duration
                            .between(previousTimestamp, timestamp)
                            .toMinutes();
        }

        // 8. Beneficiary history
        long beneficiaryCount =
                transaction.getBeneficiaryId() == null
                        ? 0
                        : transactionRepository
                        .countByCustomerIdAndBeneficiaryId(
                                transaction.getCustomerId(),
                                transaction.getBeneficiaryId()
                        );

        // 9. Build ML request
        MlPredictionRequest request =
                new MlPredictionRequest();

        request.setAmount(
                transaction.getAmount().doubleValue()
        );

        request.setAmount_ratio(amountRatio);

 // New device
boolean newDevice = previousTransactions.stream()
        .noneMatch(t ->
                transaction.getDeviceId() != null &&
                transaction.getDeviceId().equals(t.getDeviceId())
        );

request.setNew_device_calculated(newDevice ? 1 : 0);


// New beneficiary
boolean newBeneficiary = previousTransactions.stream()
        .noneMatch(t ->
                transaction.getBeneficiaryId() != null &&
                transaction.getBeneficiaryId().equals(t.getBeneficiaryId())
        );

request.setNew_beneficiary_calculated(
        newBeneficiary ? 1 : 0
);


// Location changed
boolean locationChanged = false;

if (!previousTransactions.isEmpty()) {

    String previousCity =
            previousTransactions.get(0).getCity();

    String currentCity =
            transaction.getCity();

    locationChanged =
            currentCity != null &&
            previousCity != null &&
            !currentCity.equalsIgnoreCase(previousCity);
}

request.setLocation_changed_calculated(
        locationChanged ? 1 : 0
);
        request.setTransactions_last_1h_calculated(
                (int) transactionsLast1h
        );

        request.setTransactions_last_24h_calculated(
                (int) transactionsLast24h
        );

        request.setFailed_attempts(
                transaction.getFailedAttempts() != null
                        ? transaction.getFailedAttempts()
                        : 0
        );

        int hour = timestamp.getHour();

        request.setHour(hour);

        request.setIs_night(
                hour < 6 || hour >= 23 ? 1 : 0
        );

        request.setTime_since_last_transaction_minutes(
                timeSinceLastTransaction
        );

        request.setBeneficiary_transaction_count(
                (int) beneficiaryCount
        );

        // 10. Ask Python ML service
        MlPredictionResponse response = mlClient.predict(request);

        RiskAssessment assessment = new RiskAssessment();
         
        assessment.setTransactionId(transaction.getTransactionId());
        assessment.setFraudProbability(
        java.math.BigDecimal.valueOf(
                response.getFraud_probability()
        )
);
        assessment.setRiskScore(response.getRisk_score());
        assessment.setRiskLevel(response.getRisk_level());
         
        String reasonsJson = response.getReasons()
                 .stream()
                 .map(reason -> "\"" + reason.replace("\"", "\\\"") + "\"")
                 .collect(Collectors.joining(",", "[", "]"));
         
         assessment.setReasons(reasonsJson);
         assessment.setCreatedAt(LocalDateTime.now());
         
        riskAssessmentRepository.save(assessment);
        
        if ("HIGH".equals(response.getRisk_level())) {

    boolean caseExists =
            fraudCaseRepository
                    .findByTransactionId(transaction.getTransactionId())
                    .isPresent();

    if (!caseExists) {
        FraudCase fraudCase = new FraudCase();

        fraudCase.setTransactionId(transaction.getTransactionId());
        fraudCase.setStatus("OPEN");
        fraudCase.setPriority("HIGH");
        fraudCase.setDecision("PENDING");
        fraudCase.setCreatedAt(LocalDateTime.now());
        fraudCase.setUpdatedAt(LocalDateTime.now());

        fraudCaseRepository.save(fraudCase);
    }
}
    return response;
}
}