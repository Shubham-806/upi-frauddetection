package com.upifraud.platform.ml;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MlPredictionRequest {

    private double amount;
    private double amount_ratio;
    private int new_device_calculated;
    private int new_beneficiary_calculated;
    private int location_changed_calculated;
    private int transactions_last_1h_calculated;
    private int transactions_last_24h_calculated;
    private int failed_attempts;
    private int hour;
    private int is_night;
    private double time_since_last_transaction_minutes;
    private int beneficiary_transaction_count;
}