package com.orderup.identity.core;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.regex.Pattern;

/** The rules for the email and the password of a new account. */
public final class RegistrationRules {

    /** The column email in the table users has room for 100 characters. */
    private static final int MAX_EMAIL_LENGTH = 100;

    /** OWASP: a shorter password is weak when there is no second login step. */
    private static final int MIN_PASSWORD_LENGTH = 15;

    /** bcrypt cannot use more. Counted in bytes, because a letter like "ä" takes two. */
    private static final int MAX_PASSWORD_BYTES = 72;

    /** Something, then @, then a domain with a dot, without spaces. */
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s.]+(\\.[^@\\s.]+)+");

    private RegistrationRules() {
        // Only static methods
    }

    /** Returns the first problem, or nothing if the email and the password are fine. */
    public static Optional<RegistrationProblem> check(String email, String password) {
        if (email.length() > MAX_EMAIL_LENGTH || !EMAIL.matcher(email).matches()) {
            return Optional.of(RegistrationProblem.INVALID_EMAIL);
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            return Optional.of(RegistrationProblem.PASSWORD_TOO_SHORT);
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            return Optional.of(RegistrationProblem.PASSWORD_TOO_LONG);
        }
        return Optional.empty();
    }
}