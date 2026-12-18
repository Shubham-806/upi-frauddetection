package com.upifraud.platform.transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "transactions")
@Getter
@Setter
public class Transaction {

    @Id
    @Column(name = "transaction_id")
    private String transactionId;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(name = "device_id")
    private String deviceId;

    @Column(name = "beneficiary_id")
    private String beneficiaryId;

    @Column(name = "merchant_id")
    private String merchantId;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(name = "transaction_type")
    private String transactionType;

    private String city;

    private LocalDateTime timestamp;

    @Column(name = "failed_attempts")
    private Integer failedAttempts;

    private Boolean fraud;

    @Column(name = "fraud_type")
    private String fraudType;
}