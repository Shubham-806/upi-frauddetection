package com.upifraud.platform.transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(String transactionId, String customerId, BigDecimal amount,
        String transactionType, String city, LocalDateTime timestamp, Boolean fraud, String fraudType) {
    static TransactionResponse from(Transaction transaction) {
        return new TransactionResponse(transaction.getTransactionId(), transaction.getCustomerId(),
                transaction.getAmount(), transaction.getTransactionType(), transaction.getCity(),
                transaction.getTimestamp(), transaction.getFraud(), transaction.getFraudType());
    }
}
