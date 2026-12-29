package com.orderup.identity.adapters;

/** The columns of the table users that the login reads, without the encrypted email (TDR 0020). */
record LoginData(long id, String passwordHash) {
}