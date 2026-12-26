package com.orderup.web.login;

import java.util.Optional;

/** What the login pages need from the backend. */
public interface LoginClient {

    /** A secret value that every form must send back, so that other websites cannot send it. */
    String getCsrfToken();

    /** Returns false when the email or the password is wrong. */
    boolean logIn(String email, String password, String csrfToken);

    void logOut(String csrfToken);

    /** Empty when nobody is logged in. */
    Optional<CurrentUser> getCurrentUser();
}