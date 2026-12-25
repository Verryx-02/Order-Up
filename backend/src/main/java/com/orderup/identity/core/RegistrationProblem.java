package com.orderup.identity.core;

/** Why a registration is refused. */
public enum RegistrationProblem {
    INVALID_EMAIL, PASSWORD_TOO_SHORT, PASSWORD_TOO_LONG, EMAIL_ALREADY_USED
}