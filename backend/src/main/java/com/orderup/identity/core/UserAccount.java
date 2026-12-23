package com.orderup.identity.core;

import java.util.Set;

/** A person who can log in. */
public record UserAccount(String email, String passwordHash, Set<Role> roles) {
}