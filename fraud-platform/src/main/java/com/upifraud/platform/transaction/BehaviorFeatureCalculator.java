package com.upifraud.platform.transaction;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/** Computes model features using transactions strictly before the current timestamp. */
public final class BehaviorFeatureCalculator {

    private BehaviorFeatureCalculator() {}

    public static Features calculate(
            double amount,
            Double averageAmount,
            String deviceId,
            String beneficiaryId,
            LocalDateTime timestamp,
            List<Transaction> priorTransactions) {
        double amountRatio = averageAmount != null && averageAmount > 0
                ? amount / averageAmount : 1.0;
        LocalDateTime oneHourAgo = timestamp.minusHours(1);
        LocalDateTime oneDayAgo = timestamp.minusHours(24);
        long lastHour = 0;
        long lastDay = 0;
        long beneficiaryCount = 0;
        LocalDateTime previousTimestamp = null;
        boolean knownDevice = deviceId == null;
        boolean knownBeneficiary = beneficiaryId == null;

        for (Transaction prior : priorTransactions) {
            LocalDateTime priorTime = prior.getTimestamp();
            if (priorTime == null || !priorTime.isBefore(timestamp)) continue;
            if (!priorTime.isBefore(oneHourAgo)) lastHour++;
            if (!priorTime.isBefore(oneDayAgo)) lastDay++;
            if (previousTimestamp == null || priorTime.isAfter(previousTimestamp)) {
                previousTimestamp = priorTime;
            }
            if (deviceId != null && deviceId.equals(prior.getDeviceId())) knownDevice = true;
            if (beneficiaryId != null && beneficiaryId.equals(prior.getBeneficiaryId())) {
                knownBeneficiary = true;
                beneficiaryCount++;
            }
        }

        double minutesSincePrevious = previousTimestamp == null
                ? 0.0 : Duration.between(previousTimestamp, timestamp).toNanos() / 60_000_000_000.0;
        return new Features(amountRatio, knownDevice ? 0 : 1, knownBeneficiary ? 0 : 1,
                lastHour, lastDay, minutesSincePrevious, beneficiaryCount);
    }

    public record Features(
            double amountRatio,
            int newDevice,
            int newBeneficiary,
            long transactionsLast1h,
            long transactionsLast24h,
            double timeSinceLastTransactionMinutes,
            long beneficiaryTransactionCount) {}
}
