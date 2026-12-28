package com.orderup.web.login;

/** What the backend answers when somebody tries to log in. */
public enum LoginResult {
    LOGGED_IN, WRONG_EMAIL_OR_PASSWORD, TOO_MANY_LOGINS, EMAIL_MUST_WAIT
}