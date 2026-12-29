package com.orderup.web.backend;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** The connection to the backend. Every class that calls the backend uses this RestClient. */
@Configuration
class BackendConfiguration {

    @Bean
    HttpClient httpClient(@Value("${backend.connect-timeout}") Duration connectTimeout) {
        return HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .build();
    }

    @Bean
    RestClient backend(@Value("${backend.url}") String url,
            HttpClient httpClient,
            @Value("${backend.answer-timeout}") Duration answerTimeout) {
        JdkClientHttpRequestFactory connection = new JdkClientHttpRequestFactory(httpClient);
        connection.setReadTimeout(answerTimeout);

        return RestClient.builder()
                .baseUrl(url)
                .requestFactory(connection)
                .requestInterceptor(new SessionForwarding())
                .build();
    }
}