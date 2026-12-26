package com.orderup.identity.core;

import java.util.Optional;

/** What the login needs from the database. An adapter implements it. */
public interface UserAccountRepository {

    Optional<UserAccount> findByEmail(String email);
    Optional<UserAccount> findById(long id);
}