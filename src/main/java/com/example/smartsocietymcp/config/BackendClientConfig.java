package com.example.smartsocietymcp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class BackendClientConfig {

    @Bean
    public RestClient backendRestClient(
            RestClient.Builder builder,
            @Value("${smart-society.backend.base-url}") String baseUrl) {

        return builder
                .baseUrl(baseUrl)
                .build();
    }
}