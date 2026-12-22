package com.upifraud.platform.transaction;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class BehaviorFeatureCalculatorTest {

    @Test
    void calculatesFeaturesFromStrictlyEarlierTransactions() {
        LocalDateTime current = LocalDateTime.of(2025, 1, 2, 12, 0);
        List<Transaction> history = List.of(
                transaction(current.minusHours(24), "old", "B1"),
                transaction(current.minusHours(1), "D1", "B2"),
                transaction(current.minusMinutes(30), "D1", "B1"),
                transaction(current, "D1", "B1"));

        BehaviorFeatureCalculator.Features result = BehaviorFeatureCalculator.calculate(
                250, 100.0, "D1", "B1", current, history);

        assertEquals(2.5, result.amountRatio());
        assertEquals(0, result.newDevice());
        assertEquals(0, result.newBeneficiary());
        assertEquals(2, result.transactionsLast1h());
        assertEquals(3, result.transactionsLast24h());
        assertEquals(30.0, result.timeSinceLastTransactionMinutes());
        assertEquals(2, result.beneficiaryTransactionCount());
    }

    @Test
    void emptyHistoryUsesTrainingDefaults() {
        BehaviorFeatureCalculator.Features result = BehaviorFeatureCalculator.calculate(
                250, 0.0, "D1", "B1", LocalDateTime.of(2025, 1, 2, 12, 0), List.of());

        assertEquals(1.0, result.amountRatio());
        assertEquals(1, result.newDevice());
        assertEquals(1, result.newBeneficiary());
        assertEquals(0, result.timeSinceLastTransactionMinutes());
        assertEquals(0, result.beneficiaryTransactionCount());
    }

    private static Transaction transaction(LocalDateTime timestamp, String device, String beneficiary) {
        Transaction transaction = new Transaction();
        transaction.setTimestamp(timestamp);
        transaction.setDeviceId(device);
        transaction.setBeneficiaryId(beneficiary);
        return transaction;
    }
}
