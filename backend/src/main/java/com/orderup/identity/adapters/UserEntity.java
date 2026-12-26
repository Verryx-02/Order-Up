package com.orderup.identity.adapters;

import java.util.Set;

import com.orderup.identity.core.Role;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

/** One row of the table users, with its roles from user_roles. */
@Entity
@Table(name = "users")
class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String emailLookup; // kh

    private String emailSalt; // s

    private String emailNonce; // n

    private String emailCiphertext; // c

    private String passwordHash; // h, with its salt (sp) and the Argon2id settings

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role")
    @Enumerated(EnumType.STRING)
    private Set<Role> roles;

    protected UserEntity() {
        // JPA needs an empty constructor
    }

    UserEntity(String emailLookup, EncryptedEmail email, String passwordHash, Set<Role> roles) {
        this.emailLookup = emailLookup;
        this.emailSalt = email.salt();
        this.emailNonce = email.nonce();
        this.emailCiphertext = email.ciphertext();
        this.passwordHash = passwordHash;
        this.roles = roles;
    }

    Long getId() {
        return id;
    }

    EncryptedEmail getEncryptedEmail() {
        return new EncryptedEmail(emailSalt, emailNonce, emailCiphertext);
    }

    String getPasswordHash() {
        return passwordHash;
    }

    Set<Role> getRoles() {
        return roles;
    }
}