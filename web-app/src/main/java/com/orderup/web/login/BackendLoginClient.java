package com.orderup.web.login;

import java.util.Optional;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

/** Asks the backend. The RestClient passes on the session cookie. */
@Component
class BackendLoginClient implements LoginClient {

    private static final String CSRF_HEADER = "X-CSRF-TOKEN";

    private final RestClient backend;

    BackendLoginClient(RestClient backend) {
        this.backend = backend;
    }

    @Override
    public String getCsrfToken() {
        return backend.get().uri("/csrf").retrieve().body(CsrfToken.class).token();
    }

    @Override
    public LoginResult logIn(String email, String password, String csrfToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("email", email);
        form.add("password", password);
        try {
            backend.post().uri("/login")
                    .header(CSRF_HEADER, csrfToken)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .toBodilessEntity();
            return LoginResult.LOGGED_IN;
        } catch (HttpClientErrorException.Unauthorized wrongEmailOrPassword) {
            return LoginResult.WRONG_EMAIL_OR_PASSWORD;
        } catch (HttpServerErrorException.ServiceUnavailable tooManyLogins) {
            return LoginResult.TOO_MANY_LOGINS;
        } catch (HttpClientErrorException.TooManyRequests tooManyWrongPasswords) {
            return LoginResult.EMAIL_MUST_WAIT;
        }
    }

    @Override
    public void logOut(String csrfToken) {
        backend.post().uri("/logout").header(CSRF_HEADER, csrfToken).retrieve().toBodilessEntity();
    }

    @Override
    public Optional<CurrentUser> getCurrentUser() {
        try {
            return Optional.of(backend.get().uri("/me").retrieve().body(CurrentUser.class));
        } catch (HttpClientErrorException.Unauthorized notLoggedIn) {
            return Optional.empty();
        }
    }

    private record CsrfToken(String token) {
    }
}