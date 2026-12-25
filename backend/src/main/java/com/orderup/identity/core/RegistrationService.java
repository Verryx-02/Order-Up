package com.orderup.identity.core;

import java.util.Optional;

/** Creates the account of a new customer. */
public class RegistrationService {

    private final UserAccountRepository accounts;
    private final PasswordHasher passwordHasher;

    public RegistrationService(UserAccountRepository accounts, PasswordHasher passwordHasher) {
        this.accounts = accounts;
        this.passwordHasher = passwordHasher;
    }

    /** Saves the new customer and returns nothing, or saves nobody and returns the problem. */
    public Optional<RegistrationProblem> register(String email, String password) {
        Optional<RegistrationProblem> problem = RegistrationRules.check(email, password);
        if (problem.isPresent()) {
            return problem;
        }
        if (accounts.findByEmail(email).isPresent()) {
            return Optional.of(RegistrationProblem.EMAIL_ALREADY_USED);
        }
        accounts.addCustomer(email, passwordHasher.hash(password));
        return Optional.empty();
    }
}