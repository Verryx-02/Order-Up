package com.orderup.identity.adapters;

import jakarta.servlet.DispatcherType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.savedrequest.NullRequestCache;

/** The rules of the login. The backend answers with status codes, the web app shows the pages. */
@Configuration
@EnableMethodSecurity // lets a method say which role it needs, with @PreAuthorize
class SecurityConfiguration {

    private static final Logger LOG = LoggerFactory.getLogger(SecurityConfiguration.class);

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(requests -> requests
                        // The error page needs no login. Otherwise an internal error (500) would become "not logged in" (401)
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        // Open without login:
                        // /csrf, because nobody could log in without it
                        // /actuator/health, because the health check on the production PC has no login and would be refused
                        .requestMatchers("/csrf", "/actuator/health").permitAll()
                        // The menu, because customers read it before they log in. After /menu/dishes/ only a number is
                        // open, so any other page under /menu stays closed until somebody opens it on purpose
                        .requestMatchers(HttpMethod.GET, "/menu", "/menu/dishes/{id:\\d+}").permitAll()
                        .anyRequest().authenticated())
                .formLogin(login -> login
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .successHandler((request, response, user) -> response.setStatus(HttpStatus.NO_CONTENT.value()))
                        .failureHandler((request, response, error) -> {
                            HttpStatus status = statusOf(error);
                            LOG.warn("A login failed: {}", status); // no email and no user ID: they are personal data
                            response.setStatus(status.value());
                        }))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                // Spring would remember a refused request in a new session, to go back to it after the login.
                // The web app decides where to go, so visitors without login need no session
                .requestCache(cache -> cache.requestCache(new NullRequestCache()))
                .exceptionHandling(errors -> errors
                        .accessDeniedHandler((request, response, error) -> response.setStatus(HttpStatus.FORBIDDEN.value()))
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .build();
    }

    /** Only a wrong email or password is 401. Every other problem must not look like one. */
    static HttpStatus statusOf(AuthenticationException error) {
        return switch (error) {
            case BadCredentialsException _ -> HttpStatus.UNAUTHORIZED;
            case TooManyLoginsException _ -> HttpStatus.SERVICE_UNAVAILABLE;
            case EmailMustWaitException _ -> HttpStatus.TOO_MANY_REQUESTS;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

    @Bean
    PasswordEncoder passwordEncoder(@Value("${orderup.password-pepper}") String pepper) {
        return new PepperedPasswordEncoder(pepper);
    }
}