package com.orderup.identity.adapters;

import org.springframework.security.core.AuthenticationException;

/** Too many wrong passwords for this email. It must wait before the next try, see LoginAttempts. */
class EmailMustWaitException extends AuthenticationException {

    EmailMustWaitException() {
        super("Too many wrong passwords for this email");
    }
}