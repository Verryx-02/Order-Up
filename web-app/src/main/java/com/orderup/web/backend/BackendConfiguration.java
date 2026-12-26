package com.orderup.web.backend;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/** The connection to the backend. Every class that calls the backend uses this RestClient. */
@Configuration
class BackendConfiguration {

    @Bean
    RestClient backend(@Value("${backend.url}") String url) {
        return RestClient.builder()
                .baseUrl(url)
                .requestInterceptor(new SessionForwarding())
                .build();
    }
}