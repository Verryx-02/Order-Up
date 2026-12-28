package com.orderup.web;

import java.io.IOException;
import java.net.CookieManager;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Controller;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

/** Uses the pages like a browser does. A small fake backend, written below, gives the answers. */
@Tag("issue-32")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(LoginTest.TestPages.class)
class LoginTest {

    private static final HttpServer BACKEND = startFakeBackend();

    @LocalServerPort
    int port;

    private final HttpClient browser = HttpClient.newBuilder()
            .cookieHandler(new CookieManager())
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    @DynamicPropertySource
    static void useTheFakeBackend(DynamicPropertyRegistry settings) {
        settings.add("backend.answer-timeout", () -> "3s");
        settings.add("backend.url", () -> "http://localhost:" + BACKEND.getAddress().getPort());
    }

    @AfterAll
    static void stopTheFakeBackend() {
        BACKEND.stop(0);
    }

    @Test
    void userLogsInAndLogsOut() throws Exception {
        assertThat(open("/login").body()).contains("name=\"email\"", "name=\"password\"");
        assertThat(open("/account").body()).contains("Log in");

        assertThat(send("/login", "email=anna@example.com&password=right").body()).contains("Welcome to Order Up");
        assertThat(open("/account").body()).contains("Log out");

        send("/logout", "");
        assertThat(open("/account").body()).contains("Log in");
    }

    @Test
    void wrongPasswordShowsAMessage() throws Exception {
        open("/login");

        assertThat(send("/login", "email=anna@example.com&password=wrong").body())
                .contains("The email or the password is wrong.");
    }

    @Test
    void whenTooManyPeopleLogInThePageAsksToTryAgain() throws Exception {
        open("/login");

        assertThat(send("/login", "email=anna@example.com&password=busy").body())
                .contains("Please try again in a moment.");
    }

    @Test
    void afterTooManyAttemptsThePageSaysToTryAgainLater() throws Exception {
        open("/login");

        // The form stays, because another email does not have to wait
        assertThat(send("/login", "email=anna@example.com&password=wait").body())
                .contains("Too many attempts. Please try again later.", "name=\"password\"");
    }

    @Test
    void anOldLoginPageAsksToTryAgain() throws Exception {
        assertThat(send("/login", "email=anna@example.com&password=right", "old-token").body())
                .contains("This page is out of date. Please try again.");
    }

    @Test
    void whoIsAlreadyLoggedInGoesToTheHomePage() throws Exception {
        send("/login", "email=anna@example.com&password=right");

        // The login page in a second tab still has the old token
        assertThat(send("/login", "email=anna@example.com&password=right", "old-token").body())
                .contains("Welcome to Order Up");
    }

    @Test
    void whoIsNotLoggedInIsSentToTheLoginPage() throws Exception {
        assertThat(open("/test/needs-login").body()).contains("<h1>Log in</h1>");
    }

    @Test
    void whoHasTheWrongRoleIsRefused() throws Exception {
        HttpResponse<String> page = open("/test/needs-another-role");

        assertThat(page.statusCode()).isEqualTo(403);
        assertThat(page.body()).contains("You cannot open this page.");
    }

    @Test
    void aBackendThatFailsShowsAFriendlyMessage() throws Exception {
        HttpResponse<String> page = open("/test/backend-fails");

        assertThat(page.statusCode()).isEqualTo(503);
        assertThat(page.body()).contains("Order Up is not available right now.");
    }

    @Test
    void aBackendThatIsOffShowsAFriendlyMessage() throws Exception {
        HttpResponse<String> page = open("/test/backend-is-off");

        assertThat(page.statusCode()).isEqualTo(503);
        assertThat(page.body()).contains("Order Up is not available right now.");
    }

    @Test
    @Timeout(10)
    void aBackendThatNeverAnswersShowsAFriendlyMessage() throws Exception {
        HttpResponse<String> page = open("/test/backend-never-answers");

        assertThat(page.statusCode()).isEqualTo(503);
        assertThat(page.body()).contains("Order Up is not available right now.");
    }

    @Test
    void anAnswerThatStopsInTheMiddleShowsAFriendlyMessage() throws Exception {
        HttpResponse<String> page = open("/test/backend-stops-in-the-middle");

        assertThat(page.statusCode()).isEqualTo(503);
        assertThat(page.body()).contains("Order Up is not available right now.");
    }

    private HttpResponse<String> open(String path) throws Exception {
        return browser.send(request(path).build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> send(String path, String form) throws Exception {
        return send(path, form, "test-token");
    }

    private HttpResponse<String> send(String path, String form, String csrfToken) throws Exception {
        return browser.send(request(path)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form + "&csrfToken=" + csrfToken))
                .build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
    }

    /** Pages that only exist in this test, because no real page needs a login yet. */
    @Controller
    static class TestPages {

        @Autowired
        RestClient backend;

        @GetMapping("/test/needs-login")
        String needsLogin() {
            return pageThatAsks("/answers-401");
        }

        @GetMapping("/test/needs-another-role")
        String needsAnotherRole() {
            return pageThatAsks("/answers-403");
        }

        @GetMapping("/test/backend-fails")
        String backendFails() {
            return pageThatAsks("/answers-500");
        }

        @GetMapping("/test/backend-never-answers")
        String backendNeverAnswers() {
            return pageThatAsks("/never-answers");
        }

        @GetMapping("/test/backend-is-off")
        String backendIsOff() {
            return pageThatAsks(addressWhereNobodyAnswers());
        }

        @GetMapping("/test/backend-stops-in-the-middle")
        String backendStopsInTheMiddle() {
            backend.get().uri("/stops-in-the-middle").retrieve().body(String.class);
            return "home";
        }

        private String pageThatAsks(String backendPath) {
            backend.get().uri(backendPath).retrieve().toBodilessEntity();
            return "home";
        }
    }

    /** Answers like the real backend. Only the cookie "SESSION=anna" is logged in. */
    private static HttpServer startFakeBackend() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/csrf", call -> answer(call, 200, "{\"token\":\"test-token\"}"));
            server.createContext("/me", call -> {
                boolean loggedIn = "SESSION=anna".equals(call.getRequestHeaders().getFirst("Cookie"));
                answer(call, loggedIn ? 200 : 401, "{\"roles\":[\"CUSTOMER\"]}");
            });
            server.createContext("/login", call -> {
                String form = new String(call.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                if (!hasCsrfToken(call)) {
                    answer(call, 403, "");
                    return;
                }
                if (form.contains("password=busy")) {
                    answer(call, 503, "");
                    return;
                }
                if (form.contains("password=wait")) {
                    answer(call, 429, "");
                    return;
                }
                boolean right = form.contains("password=right");
                if (right) {
                    call.getResponseHeaders().add("Set-Cookie", "SESSION=anna; Path=/; HttpOnly");
                }
                answer(call, right ? 204 : 401, "");
            });
            server.createContext("/logout", call -> {
                if (hasCsrfToken(call)) {
                    call.getResponseHeaders().add("Set-Cookie", "SESSION=; Path=/; Max-Age=0");
                }
                answer(call, 204, "");
            });
            server.createContext("/answers-401", call -> answer(call, 401, ""));
            server.createContext("/answers-403", call -> answer(call, 403, ""));
            server.createContext("/answers-500", call -> answer(call, 500, ""));
            server.createContext("/never-answers", call -> { });
            server.createContext("/stops-in-the-middle", call -> {
                call.sendResponseHeaders(200, 100);
                call.getResponseBody().write("half".getBytes(StandardCharsets.UTF_8));
                call.getResponseBody().flush();
                call.close();
            });
            server.start();
            return server;
        } catch (IOException e) {
            throw new IllegalStateException("The fake backend does not start", e);
        }
    }

    /** An address with a free port: no program is running there, like a backend that is off. */
    private static String addressWhereNobodyAnswers() {
        try (ServerSocket freePort = new ServerSocket(0)) {
            return "http://localhost:" + freePort.getLocalPort();
        } catch (IOException e) {
            throw new IllegalStateException("No free port found", e);
        }
    }

    private static boolean hasCsrfToken(HttpExchange call) {
        return "test-token".equals(call.getRequestHeaders().getFirst("X-CSRF-TOKEN"));
    }

    private static void answer(HttpExchange call, int status, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        call.getResponseHeaders().add("Content-Type", "application/json");
        call.sendResponseHeaders(status, body.length == 0 ? -1 : body.length);
        call.getResponseBody().write(body);
        call.close();
    }
}