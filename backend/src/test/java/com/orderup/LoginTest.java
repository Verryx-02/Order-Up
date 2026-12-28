package com.orderup;

import java.net.CookieManager;
import java.net.HttpCookie;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.orderup.identity.core.Role;
import com.orderup.identity.core.UserAccountRepository;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

/** Logs in and out over real HTTP, like the web app does. Every test creates its own user. */
@Tag("issue-32")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import({TestcontainersConfiguration.class, LoginTest.ManagerOnlyController.class, LoginTest.UserIdController.class})
class LoginTest {

    private static final String PASSWORD = "a-test-password";

    @LocalServerPort
    int port;

    @Autowired
    UserAccountRepository accounts;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void userLogsInWithTheRightPassword() throws Exception {
        String email = createUser("KITCHEN");
        Client client = new Client();

        assertThat(client.logIn(email, PASSWORD)).isEqualTo(204);

        HttpResponse<String> me = client.get("/me");
        assertThat(me.statusCode()).isEqualTo(200);
        assertThat(me.body()).contains("KITCHEN").doesNotContain(email);
    }

    @Test
    void theLoginDoesNotDecryptTheEmail() throws Exception {
        String email = createUser("CUSTOMER");
        long id = accounts.findByEmail(email).orElseThrow().id();
        jdbc.update("update users set email_ciphertext = 'not-readable' where id = ?", id);

        assertThat(new Client().logIn(email, PASSWORD)).isEqualTo(204);
    }

    @Test
    void aDatabaseErrorDuringTheLoginIsNotMistakenForAWrongPassword() throws Exception {
        String email = createUser("CUSTOMER");

        jdbc.execute("alter table user_roles rename to user_roles_off");
        try {
            assertThat(new Client().logIn(email, PASSWORD)).isEqualTo(500);
        } finally {
            jdbc.execute("alter table user_roles_off rename to user_roles");
        }
    }

    @Test
    void theOtherModulesGetTheUserIdNotTheEmail() throws Exception {
        String email = createUser("CUSTOMER");
        long id = accounts.findByEmail(email).orElseThrow().id();
        Client client = new Client();
        client.logIn(email, PASSWORD);

        assertThat(client.get("/test/user-id").body()).isEqualTo(String.valueOf(id));
    }

    @Test
    void wrongPasswordIsRefused() throws Exception {
        String email = createUser("CUSTOMER");
        Client client = new Client();

        assertThat(client.logIn(email, "wrong-password")).isEqualTo(401);
        assertThat(client.get("/me").statusCode()).isEqualTo(401);
    }

    @Test
    void unknownEmailGetsTheSameAnswerAsAWrongPassword() throws Exception {
        assertThat(new Client().logIn("nobody@example.com", PASSWORD)).isEqualTo(401);
    }

    @Test
    void anOldPageIsNotMistakenForAWrongPassword() throws Exception {
        String rightLogin = "email=" + createUser("CUSTOMER") + "&password=" + PASSWORD;

        assertThat(new Client().post("/login", rightLogin, "old-token")).isEqualTo(403);
    }

    @Test
    void afterFiveWrongPasswordsTheEmailMustWait() throws Exception {
        String email = createUser("CUSTOMER");
        String otherEmail = createUser("CUSTOMER");

        assertThat(logInWithWrongPassword(email, 5)).containsOnly(401);

        // Now even the right password is refused, but only for this email
        assertThat(new Client().logIn(email, PASSWORD)).isEqualTo(429);
        assertThat(new Client().logIn(otherEmail, PASSWORD)).isEqualTo(204);

        endAllWaits();
        assertThat(new Client().logIn(email, PASSWORD)).isEqualTo(204);
    }

    @Test
    void anEmailThatIsNotRegisteredMustWaitToo() throws Exception {
        String unknownEmail = UUID.randomUUID() + "@example.com";

        assertThat(logInWithWrongPassword(unknownEmail, 6)).containsExactly(401, 401, 401, 401, 401, 429);
    }

    @Test
    void aRightPasswordStartsAtZeroAgain() throws Exception {
        String email = createUser("CUSTOMER");

        logInWithWrongPassword(email, 4);
        assertThat(new Client().logIn(email, PASSWORD)).isEqualTo(204);

        logInWithWrongPassword(email, 4);
        assertThat(new Client().logIn(email, PASSWORD)).isEqualTo(204);
    }

    @Test
    void theWaitGetsLongerUpTo15Minutes() throws Exception {
        String email = UUID.randomUUID() + "@example.com";
        List<Integer> minutes = new ArrayList<>();

        for (int attempt = 1; attempt <= 10; attempt++) {
            logInWithWrongPassword(email, 1);
            minutes.add(minutesOfTheLastWait());
            endAllWaits();
        }

        assertThat(minutes).containsExactly(0, 0, 0, 0, 1, 2, 4, 8, 15, 15);
    }

    @Test
    void manyAttemptsAtTheSameMomentCannotGetAroundTheLimit() throws Exception {
        String email = createUser("CUSTOMER");
        Callable<Integer> wrongLogin = () -> new Client().logIn(email, "wrong-password");

        try (ExecutorService logins = Executors.newFixedThreadPool(20)) {
            List<Integer> answers = logins.invokeAll(Collections.nCopies(20, wrongLogin)).stream()
                    .map(Future::resultNow)
                    .toList();

            assertThat(answers).containsOnly(401, 429);
            assertThat(Collections.frequency(answers, 401)).isEqualTo(5);
        }
    }

    @Test
    void aDatabaseErrorDoesNotCountAsAWrongPassword() throws Exception {
        String email = createUser("CUSTOMER");

        jdbc.execute("alter table user_roles rename to user_roles_off");
        try {
            for (int attempt = 1; attempt <= 6; attempt++) {
                assertThat(new Client().logIn(email, PASSWORD)).isEqualTo(500);
            }
        } finally {
            jdbc.execute("alter table user_roles_off rename to user_roles");
        }

        assertThat(new Client().logIn(email, PASSWORD)).isEqualTo(204);
    }

    @Test
    @ExtendWith(OutputCaptureExtension.class)
    void theLogSaysWhyALoginFailedButNotWho(CapturedOutput log) throws Exception {
        String email = createUser("CUSTOMER");

        logInWithWrongPassword(email, 6);

        assertThat(log)
                .contains("A login failed: 401 UNAUTHORIZED", "A login failed: 429 TOO_MANY_REQUESTS")
                .doesNotContain(email);
    }

    @Test
    void logoutEndsTheSessionOnTheServer() throws Exception {
        String email = createUser("CUSTOMER");
        Client client = new Client();
        client.logIn(email, PASSWORD);
        Client copiedSession = client.copy();
        assertThat(copiedSession.get("/me").statusCode()).isEqualTo(200);

        assertThat(client.post("/logout", "")).isEqualTo(204);

        // Even someone who copied the session ID before the logout is refused
        assertThat(copiedSession.get("/me").statusCode()).isEqualTo(401);
    }

    @Test
    void aVisitorWithoutLoginGetsNoSession() throws Exception {
        assertThat(new Client().get("/me").headers().firstValue("Set-Cookie")).isEmpty();

        // The same after a logout
        Client client = new Client();
        client.logIn(createUser("CUSTOMER"), PASSWORD);
        client.post("/logout", "");
        assertThat(client.get("/me").headers().firstValue("Set-Cookie")).isEmpty();
    }

    @Test
    void whatIsReservedForManagersIsRefusedToTheOthers() throws Exception {
        Client manager = new Client();
        manager.logIn(createUser("MANAGER"), PASSWORD);
        assertThat(manager.get("/test/manager-only").statusCode()).isEqualTo(200);

        for (String role : List.of("CUSTOMER", "KITCHEN", "COLLECTION")) {
            Client other = new Client();
            other.logIn(createUser(role), PASSWORD);
            assertThat(other.get("/test/manager-only").statusCode()).as(role).isEqualTo(403);
        }
    }

    @Test
    void testUsersDoNotExistWithoutTheLocalProfile() {
        for (Role role : Role.values()) {
            String email = role.name().toLowerCase(Locale.ROOT) + "@orderup.test";
            assertThat(accounts.findByEmail(email)).as(email).isEmpty();
        }
    }

    private String createUser(String role) {
        String email = UUID.randomUUID() + "@example.com";
        accounts.add(email, passwordEncoder.encode(PASSWORD), Set.of(Role.valueOf(role)));
        return email;
    }


    private List<Integer> logInWithWrongPassword(String email, int times) throws Exception {
        List<Integer> answers = new ArrayList<>();
        for (int i = 0; i < times; i++) {
            answers.add(new Client().logIn(email, "wrong-password"));
        }
        return answers;
    }

    /** So that the tests of the login limit do not have to wait for minutes. */
    private void endAllWaits() {
        jdbc.update("update login_attempts set wait_until = now() where wait_until is not null");
    }

    private int minutesOfTheLastWait() {
        return jdbc.queryForObject("""
                select coalesce(extract(epoch from wait_until - last_attempt_at) / 60, 0)
                from login_attempts order by last_attempt_at desc limit 1
                """, Integer.class);
    }

    /** An address that only exists in this test, because no real page needs a role yet. */
    @RestController
    static class ManagerOnlyController {

        @GetMapping("/test/manager-only")
        @PreAuthorize("hasRole('MANAGER')")
        String managerOnly() {
            return "ok";
        }
    }

    /** Asks who is logged in, the way the cart and the orders will do it. */
    @RestController
    static class UserIdController {

        @GetMapping("/test/user-id")
        String userId(Authentication user) {
            return user.getName();
        }
    }

    /** Behaves like a browser: it keeps the session cookie between the requests. */
    private class Client {

        private final CookieManager cookies = new CookieManager();
        private final HttpClient http = HttpClient.newBuilder().cookieHandler(cookies).build();

        HttpResponse<String> get(String path) throws Exception {
            return http.send(HttpRequest.newBuilder(uri(path)).build(), HttpResponse.BodyHandlers.ofString());
        }

        int post(String path, String form) throws Exception {
            return post(path, form, JsonMapper.shared().readTree(get("/csrf").body()).get("token").asString());
        }

        int post(String path, String form, String csrfToken) throws Exception {
            HttpRequest request = HttpRequest.newBuilder(uri(path))
                    .header("X-CSRF-TOKEN", csrfToken)
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(form))
                    .build();
            return http.send(request, HttpResponse.BodyHandlers.ofString()).statusCode();
        }

        int logIn(String email, String password) throws Exception {
            return post("/login", "email=" + encode(email) + "&password=" + encode(password));
        }

        Client copy() {
            Client copy = new Client();
            for (HttpCookie cookie : cookies.getCookieStore().getCookies()) {
                copy.cookies.getCookieStore().add(uri("/"), cookie);
            }
            return copy;
        }

        private URI uri(String path) {
            return URI.create("http://localhost:" + port + path);
        }

        private String encode(String value) {
            return URLEncoder.encode(value, StandardCharsets.UTF_8);
        }
    }
}