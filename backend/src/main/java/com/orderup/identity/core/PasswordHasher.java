package com.orderup.identity.core;

/** Turns a password into a hash, so that we never save the password itself. An adapter implements it. */
public interface PasswordHasher {

    String hash(String password);
}