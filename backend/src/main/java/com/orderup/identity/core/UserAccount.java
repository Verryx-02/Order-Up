package com.orderup.identity.core;

import java.util.Set;

/** What the login needs to know about a user. The email is not here on purpose: it is personal data (TDR 0020). */
public record UserAccount(long id, String passwordHash, Set<Role> roles) {
}