package com.orderup.identity;

import java.time.Instant;

/**
 * What the email with the reset link needs. Notification adds the address of the web app to build the link.
 *
 * @param email      where to send it
 * @param token      secret: whoever has it can choose a new password for this user
 * @param validUntil when the token stops working, to tell the user
 */
public record PasswordResetMail(String email, String token, Instant validUntil) {

    /** Hides the email address and the token, because a record prints all its values and could end up in a log. */
    @Override
    public String toString() {
        return "PasswordResetMail[validUntil=" + validUntil + "]";
    }
}
