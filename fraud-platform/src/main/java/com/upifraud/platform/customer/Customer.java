package com.upifraud.platform.customer;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "customers")
@Getter
@Setter
public class Customer {

    @Id
    @Column(name = "customer_id")
    private String customerId;

    private String name;

    private Integer age;

    private String city;

    @Column(name = "account_age_days")
    private Integer accountAgeDays;

    @Column(name = "avg_transaction_amount")
    private BigDecimal avgTransactionAmount;

    @Column(name = "usual_transaction_count")
    private Integer usualTransactionCount;
}