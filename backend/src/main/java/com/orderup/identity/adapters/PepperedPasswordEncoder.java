package com.orderup.identity.adapters;

import java.util.HexFormat;
import java.util.concurrent.Semaphore;
import java.util.function.Supplier;

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Makes the hash of a password (h) with Argon2id. Before that, it adds the pepper (π): a secret that is not in the database.
 * Someone who steals only the database cannot even start to guess the passwords.
 * The letters are explained in TDR 0020.
 */
class PepperedPasswordEncoder implements PasswordEncoder {

    private static final int PEPPER_BYTES = 32; // π, 256 bits
    private static final int SALT_BYTES = 16; // sp, 128 bits
    private static final int HASH_BYTES = 32; // h, 256 bits

    // The minimum that OWASP recommends for Argon2id. The ready-made settings of Spring use less memory
    private static final int PARALLELISM = 1;
    private static final int MEMORY_KIB = 19 * 1024; // 19 MiB
    private static final int ITERATIONS = 2;

    private static final int MAX_HASHES = 2;
    private static final int MAX_WAITING = 50;

    // Makes a new salt (sp) for every password, and saves it in the hash together with the settings
    private final PasswordEncoder argon2 =
            new Argon2PasswordEncoder(SALT_BYTES, HASH_BYTES, PARALLELISM, MEMORY_KIB, ITERATIONS);
    private final String pepper; // π

    // Every hash needs 19 MiB of memory. Without this limit, a few logins at the same moment could use all of it
    private final Semaphore hashesAtTheSameTime = new Semaphore(MAX_HASHES);

    // One place for every login that is hashing or waiting. When all are taken, the next login is refused at once:
    // too many waiting logins would keep the whole site busy
    private final Semaphore places = new Semaphore(MAX_HASHES + MAX_WAITING);

    PepperedPasswordEncoder(String pepper) {
        if (HexFormat.of().parseHex(pepper).length != PEPPER_BYTES) {
            throw new IllegalArgumentException("The pepper must have 256 bits");
        }
        this.pepper = pepper;
    }

    @Override
    public String encode(CharSequence password) {
        return waitAndHash(() -> argon2.encode(password + pepper)); // h = Argon2id(p + π, sp)
    }

    @Override
    public boolean matches(CharSequence password, String savedHash) {
        // Makes the hash again, with the salt (sp) and the settings from the saved hash (h), and compares the two
        return waitAndHash(() -> argon2.matches(password + pepper, savedHash));
    }

    private <T> T waitAndHash(Supplier<T> hash) {
        if (!places.tryAcquire()) {
            throw new TooManyLoginsException();
        }
        try {
            hashesAtTheSameTime.acquireUninterruptibly();
            try {
                return hash.get();
            } finally {
                hashesAtTheSameTime.release();
            }
        } finally {
            places.release();
        }
    }
}