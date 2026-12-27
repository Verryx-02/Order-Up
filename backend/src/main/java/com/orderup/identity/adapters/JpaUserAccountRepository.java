package com.orderup.identity.adapters;

import java.util.Optional;
import java.util.Set;

import com.orderup.identity.core.Role;
import com.orderup.identity.core.UserAccount;
import com.orderup.identity.core.UserAccountRepository;

import org.springframework.stereotype.Component;

/** Saves and reads the accounts in PostgreSQL. The emails are only encrypted here, never decrypted (TDR 0020). */
@Component
class JpaUserAccountRepository implements UserAccountRepository {

    private final UserJpaRepository users;
    private final EmailLookup emailLookup;
    private final EmailEncryption emailEncryption;

    JpaUserAccountRepository(UserJpaRepository users, EmailLookup emailLookup, EmailEncryption emailEncryption) {
        this.users = users;
        this.emailLookup = emailLookup;
        this.emailEncryption = emailEncryption;
    }

    @Override
    public Optional<UserAccount> findByEmail(String email) {
        return users.findByEmailLookup(emailLookup.hash(email))
                .map(user -> new UserAccount(user.id(), user.passwordHash(), users.findRoles(user.id())));
    }

    @Override
    public UserAccount add(String email, String passwordHash, Set<Role> roles) {
        UserEntity saved = users.save(
                new UserEntity(emailLookup.hash(email), emailEncryption.encrypt(email), passwordHash, roles));
        return new UserAccount(saved.getId(), passwordHash, roles);
    }
}