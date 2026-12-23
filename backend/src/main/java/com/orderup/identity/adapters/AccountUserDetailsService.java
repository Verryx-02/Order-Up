package com.orderup.identity.adapters;

import com.orderup.identity.core.Role;
import com.orderup.identity.core.UserAccount;
import com.orderup.identity.core.UserAccountRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

/** Gives Spring Security the account of the person who is logging in. */
@Component
class AccountUserDetailsService implements UserDetailsService {

    private final UserAccountRepository accounts;

    AccountUserDetailsService(UserAccountRepository accounts) {
        this.accounts = accounts;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        UserAccount account = accounts.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("No account with this email"));

        return User.withUsername(account.email())
                .password(account.passwordHash())
                .roles(account.roles().stream().map(Role::name).toArray(String[]::new))
                .build();
    }
}