package com.orderup.identity.adapters;

import com.orderup.identity.core.RegistrationService;
import com.orderup.identity.core.UserAccountRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Gives the registration what it needs: the database and the password hashing of Spring Security. */
@Configuration
class RegistrationConfiguration {

    @Bean
    RegistrationService registrationService(UserAccountRepository accounts, PasswordEncoder passwordEncoder) {
        return new RegistrationService(accounts, passwordEncoder::encode);
    }
}