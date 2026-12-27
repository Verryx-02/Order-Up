package com.orderup;

import java.net.CookieManager;
import java.net.HttpCookie;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import com.orderup.identity.core.Role;
import com.orderup.identity.core.UserAccountRepository;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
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