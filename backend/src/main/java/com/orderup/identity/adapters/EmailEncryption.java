package com.orderup.identity.adapters;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.HexFormat;

import javax.crypto.Cipher;
import javax.crypto.KDF;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.HKDFParameterSpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Encrypts the emails, and makes them readable again. Every email has its own key, made from the master key. */
@Component
class EmailEncryption {

    private static final int KEY_BYTES = 32;
    private static final int SALT_BYTES = 16;
    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;

    /** Says what the keys are for. Not a secret, but it must never change: the saved emails could not be read any more. */
    private static final byte[] KEY_LABEL = "orderup email".getBytes(StandardCharsets.UTF_8);

    private static final HexFormat HEX = HexFormat.of();

    private final SecureRandom random = new SecureRandom();
    private final byte[] masterKey;

    EmailEncryption(@Value("${orderup.email-master-key}") String masterKey) {
        this.masterKey = HEX.parseHex(masterKey);
        if (this.masterKey.length != KEY_BYTES) {
            throw new IllegalArgumentException("The master key must have 256 bits");
        }
    }

    EncryptedEmail encrypt(String email) {
        // Both are new for every email: the salt gives it its own key, the nonce makes the encrypted text always different
        byte[] salt = randomBytes(SALT_BYTES); // s
        byte[] nonce = randomBytes(NONCE_BYTES); // n
        byte[] ciphertext = run(Cipher.ENCRYPT_MODE, salt, nonce, email.getBytes(StandardCharsets.UTF_8)); // c
        return new EncryptedEmail(HEX.formatHex(salt), HEX.formatHex(nonce), HEX.formatHex(ciphertext));
    }

    String decrypt(EncryptedEmail email) {
        byte[] salt = HEX.parseHex(email.salt());
        byte[] nonce = HEX.parseHex(email.nonce());
        byte[] decrypted = run(Cipher.DECRYPT_MODE, salt, nonce, HEX.parseHex(email.ciphertext()));
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    private byte[] run(int mode, byte[] salt, byte[] nonce, byte[] input) {
        try {
            Cipher aes = Cipher.getInstance("AES/GCM/NoPadding");
            aes.init(mode, keyFor(salt), new GCMParameterSpec(TAG_BITS, nonce));
            return aes.doFinal(input);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Cannot encrypt or decrypt an email", e);
        }
    }

    /** The key of one email (k), made from the master key (MK) and the salt (s). We never save it: we can make it again. */
    private SecretKey keyFor(byte[] salt) throws GeneralSecurityException {
        return KDF.getInstance("HKDF-SHA256").deriveKey("AES",
                HKDFParameterSpec.ofExtract().addIKM(masterKey).addSalt(salt).thenExpand(KEY_LABEL, KEY_BYTES));
    }

    private byte[] randomBytes(int length) {
        byte[] bytes = new byte[length];
        random.nextBytes(bytes);
        return bytes;
    }
}