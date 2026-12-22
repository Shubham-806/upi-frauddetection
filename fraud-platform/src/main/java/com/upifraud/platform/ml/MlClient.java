package com.upifraud.platform.ml;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClient;
import java.time.Duration;

@Service
public class MlClient {

    private final RestClient restClient;

    public MlClient(
            @Value("${ml.service.url:http://localhost:8000}") String baseUrl,
            @Value("${ml.service.connect-timeout:2s}") Duration connectTimeout,
            @Value("${ml.service.read-timeout:5s}") Duration readTimeout) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public MlPredictionResponse predict(MlPredictionRequest request) {

        try {
            MlPredictionResponse response = restClient.post()
                    .uri("/predict")
                    .body(request)
                    .retrieve()
                    .body(MlPredictionResponse.class);
            if (response == null) {
                throw new MlServiceUnavailableException("ML service returned an empty response", null);
            }
            return response;
        } catch (RestClientException exception) {
            throw new MlServiceUnavailableException("ML service request failed", exception);
        }
    }
}
