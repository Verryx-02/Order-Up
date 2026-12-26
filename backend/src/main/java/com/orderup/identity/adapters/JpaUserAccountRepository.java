package com.orderup.identity.adapters;

import java.util.Optional;
import java.util.Set;

import com.orderup.identity.core.Role;
import com.orderup.identity.core.UserAccount;
import com.orderup.identity.core.UserAccountRepository;

import org.springframework.stereotype.Component;

/** Saves and reads the accounts in PostgreSQL. Only here the emails are encrypted and made readable again. */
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
        return users.findByEmailLookup(emailLookup.hash(email)).map(this::toAccount);
    }

    @Override
    public Optional<UserAccount> findById(long id) {
        return users.findById(id).map(this::toAccount);
    }

    @Override
    public UserAccount add(String email, String passwordHash, Set<Role> roles) {
        return toAccount(users.save(
                new UserEntity(emailLookup.hash(email), emailEncryption.encrypt(email), passwordHash, roles)));
    }

    private UserAccount toAccount(UserEntity user) {
        String email = emailEncryption.decrypt(user.getEncryptedEmail());
        return new UserAccount(user.getId(), email, user.getPasswordHash(), Set.copyOf(user.getRoles()));
    }
}