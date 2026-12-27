package com.orderup.identity.adapters;

import org.springframework.security.authentication.AuthenticationServiceException;

/** The waiting line of the logins is full. It says nothing about the email or the password. */
class TooManyLoginsException extends AuthenticationServiceException {

    TooManyLoginsException() {
        super("Too many logins at the same time");
    }
}