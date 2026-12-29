package com.orderup.identity.adapters;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** The password check of Spring Security, with a limit for wrong passwords around it. */
@Component
class LimitedLoginProvider extends DaoAuthenticationProvider {

    private final LoginAttempts attempts;

    LimitedLoginProvider(UserDetailsService accounts, PasswordEncoder passwordEncoder, LoginAttempts attempts) {
        super(accounts);
        setPasswordEncoder(passwordEncoder);
        this.attempts = attempts;
    }

    @Override
    public Authentication authenticate(Authentication login) {
        String email = login.getName();

        // 1. Count first, so that many attempts at the same moment cannot get around the limit
        if (!attempts.count(email)) {
            throw new EmailMustWaitException();
        }
        try {
            // 2. Then Spring Security checks the password
            Authentication user = super.authenticate(login);
            // 3. It was right: start at zero again
            attempts.reset(email);
            return user;
        } catch (BadCredentialsException wrongEmailOrPassword) {
            throw wrongEmailOrPassword; // the attempt stays counted
        } catch (RuntimeException otherProblem) {
            attempts.takeBack(email); // for example a database error: not the fault of the user
            throw otherProblem;
        }
    }
}