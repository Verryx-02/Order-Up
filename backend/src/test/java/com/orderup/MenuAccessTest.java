package com.orderup;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

/** What is open under /menu without login. The menu is empty. */
@Tag("issue-35")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class MenuAccessTest {

    @LocalServerPort
    int port;

    @Autowired
    MockMvcTester mvc;

    /** Over real HTTP, because the page of an error goes through the login rules a second time. */
    @ParameterizedTest
    @CsvSource({
            "/menu,                         200",
            "/menu/dishes/1,                404",
            "/menu/dishes/1?option=2,       404",
            "/menu/dishes/not-a-number,     400",
            "/menu/dishes/1?option=letters, 400"
    })
    void aVisitorReadsTheMenuWithoutASession(String address, int status) throws Exception {
        try (HttpClient http = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + address)).build();

            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

            assertThat(response.statusCode()).isEqualTo(status);
            assertThat(response.headers().firstValue("Set-Cookie")).isEmpty();
        }
    }

    /** With a CSRF token, so the reason of the refusal is the missing login. */
    @ParameterizedTest
    @CsvSource({
            "POST,   /menu",
            "GET,    /menu/dishes",
            "POST,   /menu/dishes",
            "PUT,    /menu/dishes/1",
            "DELETE, /menu/dishes/1",
            "GET,    /menu/dishes/1/recipe",
            "GET,    /menu/categories"
    })
    void everythingElseNeedsTheLogin(String method, String address) {
        assertThat(mvc.method(HttpMethod.valueOf(method)).uri(address).with(csrf()))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }
}
