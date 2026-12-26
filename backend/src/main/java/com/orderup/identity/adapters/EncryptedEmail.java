package com.orderup.identity.adapters;

/**
 * What the database keeps of an email. Not secret: nobody can read the email without the master key (MK).
 *
 * @param salt       s, a random value that gives this email its own key
 * @param nonce      n, a random value that makes the encrypted text always different
 * @param ciphertext c, the encrypted email
 */
record EncryptedEmail(String salt, String nonce, String ciphertext) {
}