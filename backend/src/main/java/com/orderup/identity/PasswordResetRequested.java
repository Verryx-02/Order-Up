package com.orderup.identity;

/**
 * Event: a user forgot the password and asked for a link to choose a new one. Notification listens to it, gets the link
 * from {@link PasswordResets} and sends the email.
 *
 * <p>If nobody has the given email address, identity publishes nothing and answers the request in the same way.
 * Otherwise anyone could find out who has an account.
 */
// Only the user ID, never the token or the email address: Spring Modulith saves every event as readable text in the
// table event_publication. Whoever can read that table or a backup could otherwise use the token to take the account
public record PasswordResetRequested(long userId) {
}
