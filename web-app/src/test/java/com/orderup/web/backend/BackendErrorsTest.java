package com.orderup.web.backend;

import java.net.ConnectException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.ui.ConcurrentModel;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("issue-32")
@ExtendWith(OutputCaptureExtension.class)
class BackendErrorsTest {

    @Test
    void theLogSaysWhyTheBackendDoesNotAnswer(CapturedOutput log) {
        ResourceAccessException backendIsOff = new ResourceAccessException("No answer", new ConnectException());

        new BackendErrors().backendDoesNotAnswer(backendIsOff, new ConcurrentModel());

        assertThat(log).contains("The backend gave no usable answer: ConnectException");
    }

    @Test
    void theLogNeverContainsTheAnswerOfTheBackend(CapturedOutput log) {
        byte[] answer = "anna@example.com".getBytes(StandardCharsets.UTF_8);
        HttpServerErrorException backendFails = HttpServerErrorException.create(
                HttpStatus.INTERNAL_SERVER_ERROR, "", HttpHeaders.EMPTY, answer, StandardCharsets.UTF_8);

        new BackendErrors().backendDoesNotAnswer(backendFails, new ConcurrentModel());

        assertThat(log).contains("500 INTERNAL_SERVER_ERROR").doesNotContain("anna@example.com");
    }

    @Test
    void anErrorWithoutACauseIsLoggedToo(CapturedOutput log) {
        RestClientException withoutCause = new RestClientException("No cause");

        new BackendErrors().backendDoesNotAnswer(withoutCause, new ConcurrentModel());

        assertThat(log).contains("The backend gave no usable answer: RestClientException");
    }
}