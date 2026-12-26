package com.orderup.identity.adapters;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import com.orderup.identity.core.UserAccount;
import com.orderup.identity.core.UserAccountRepository;

import org.springframework.stereotype.Component;

/** Reads the accounts from PostgreSQL. */
@Component
class JpaUserAccountRepository implements UserAccountRepository {

    private final UserJpaRepository users;

    JpaUserAccountRepository(UserJpaRepository users) {
        this.users = users;
    }

    @Override
    public Optional<UserAccount> findByEmail(String email) {
        // The table only stores lowercase emails
        return users.findByEmail(email.toLowerCase(Locale.ROOT)).map(this::toAccount);
    }
    
    @Override
    public Optional<UserAccount> findById(long id) {
        return users.findById(id).map(this::toAccount);
    }

    private UserAccount toAccount(UserEntity user) {
        return new UserAccount(user.getId(), user.getEmail(), user.getPasswordHash(), Set.copyOf(user.getRoles()));
    }
}