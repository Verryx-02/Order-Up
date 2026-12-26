package com.orderup.identity.core;

import java.util.Optional;
import java.util.Set;

/** What the login needs from the database. An adapter implements it. */
public interface UserAccountRepository {

    Optional<UserAccount> findByEmail(String email);
    Optional<UserAccount> findById(long id);

    /** Saves a new user. Fails if another user has the same email. */
    UserAccount add(String email, String passwordHash, Set<Role> roles);
}