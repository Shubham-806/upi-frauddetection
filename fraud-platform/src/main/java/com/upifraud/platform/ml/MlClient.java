package com.upifraud.platform.ml;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class MlClient {

    private final RestClient restClient;

    public MlClient() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8000")
                .build();
    }

    public MlPredictionResponse predict(MlPredictionRequest request) {

        return restClient.post()
                .uri("/predict")
                .body(request)
                .retrieve()
                .body(MlPredictionResponse.class);
    }
}