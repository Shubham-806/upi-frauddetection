package com.upifraud.platform.ml;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MlPredictionResponse {

    private double fraud_probability;
    private int risk_score;
    private String risk_level;
    private List<String> reasons;
}