package com.orderup.identity.adapters;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;
import java.util.Locale;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Makes the value that finds a user by email (kh). An encrypted email is different every time, so we cannot search for it.
 * This value is always the same for the same email, and nobody can compute it without the lookup key (K).
 * The letters are explained in TDR 0020.
 */
@Component
class EmailLookup {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final int KEY_BYTES = 32;

    private final SecretKeySpec lookupKey;

    EmailLookup(@Value("${orderup.email-lookup-key}") String lookupKey) {
        byte[] key = HexFormat.of().parseHex(lookupKey);
        if (key.length != KEY_BYTES) {
            throw new IllegalArgumentException("The lookup key must have 256 bits");
        }
        this.lookupKey = new SecretKeySpec(key, HMAC_SHA256);
    }

    String hash(String email) {
        try {
            Mac hmac = Mac.getInstance(HMAC_SHA256);
            hmac.init(lookupKey);
            byte[] hash = hmac.doFinal(email.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Cannot compute the lookup value of an email", e);
        }
    }
}