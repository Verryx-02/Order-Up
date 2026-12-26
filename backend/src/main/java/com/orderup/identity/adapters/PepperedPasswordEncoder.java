package com.orderup.identity.adapters;

import java.util.HexFormat;
import java.util.concurrent.Semaphore;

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

    // Makes a new salt (sp) for every password, and saves it in the hash together with the settings
    private final PasswordEncoder argon2 =
            new Argon2PasswordEncoder(SALT_BYTES, HASH_BYTES, PARALLELISM, MEMORY_KIB, ITERATIONS);
    private final String pepper; // π

    // Every hash needs 19 MiB of memory. Without this limit, a few logins at the same moment could use all of it.
    // The other logins wait for a moment
    private final Semaphore hashesAtTheSameTime = new Semaphore(2);

    PepperedPasswordEncoder(String pepper) {
        if (HexFormat.of().parseHex(pepper).length != PEPPER_BYTES) {
            throw new IllegalArgumentException("The pepper must have 256 bits");
        }
        this.pepper = pepper;
    }

    @Override
    public String encode(CharSequence password) {
        hashesAtTheSameTime.acquireUninterruptibly();
        try {
            return argon2.encode(password + pepper); // h = Argon2id(p + π, sp)
        } finally {
            hashesAtTheSameTime.release();
        }
    }

    @Override
    public boolean matches(CharSequence password, String savedHash) {
        hashesAtTheSameTime.acquireUninterruptibly();
        try {
            // Makes the hash again, with the salt (sp) and the settings from the saved hash (h), and compares the two
            return argon2.matches(password + pepper, savedHash);
        } finally {
            hashesAtTheSameTime.release();
        }
    }
}