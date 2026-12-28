package com.orderup.identity;

import java.util.Optional;

/** The links to choose a new password. Used by notification to send them by email. */
public interface PasswordResets {

    /**
     * Creates a new reset token for a user. It works once, for a limited time, and replaces the previous one.
     *
     * <p>For the caller: call it right before sending the email, and do not store or log the answer. If sending fails,
     * call it again for the next attempt: it creates another token.
     *
     * @return empty if the user does not exist any more
     */
    // The database stores only a hash of the token, as for passwords, so identity cannot return the same token twice.
    // This is why each attempt gets a new one
    Optional<PasswordResetMail> issue(long userId);
}
