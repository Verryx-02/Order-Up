package com.orderup;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        // Same image and same sorting of names as deploy/compose.yaml
        return new PostgreSQLContainer(DockerImageName.parse("postgres:18.7-alpine"))
                .withEnv("POSTGRES_INITDB_ARGS", "--locale-provider=icu --icu-locale=en");
    }
}