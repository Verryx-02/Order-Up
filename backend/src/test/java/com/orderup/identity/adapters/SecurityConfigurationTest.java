package com.orderup.identity.adapters;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("issue-32")
class SecurityConfigurationTest {

    @Test
    void onlyAWrongEmailOrPasswordLooksLikeOne() {
        assertThat(SecurityConfiguration.statusOf(new BadCredentialsException("wrong password")))
                .isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(SecurityConfiguration.statusOf(new TooManyLoginsException()))
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(SecurityConfiguration.statusOf(new EmailMustWaitException()))
                .isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(SecurityConfiguration.statusOf(new InternalAuthenticationServiceException("database error")))
                .isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}