package com.orderup.web.backend;

import java.time.Duration;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("issue-32")
class BackendConfigurationTest {

    @Test
    void waitsOnlyTheGivenTimeToConnect() {
        Duration limit = Duration.ofSeconds(2);

        assertThat(new BackendConfiguration().httpClient(limit).connectTimeout()).contains(limit);
    }
}