package com.orderup.identity.core;

import java.util.Optional;

/** What the login and the registration need from the database. An adapter implements it. */
public interface UserAccountRepository {

    Optional<UserAccount> findByEmail(String email);
    Optional<UserAccount> findById(long id);

    /** Saves a new account. Every new account is a customer. */
    UserAccount addCustomer(String email, String passwordHash);
}