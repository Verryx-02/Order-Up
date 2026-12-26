package com.orderup.identity.adapters;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.orderup.identity.core.UserAccountRepository;

/** Tells the clients who is logged in. Spring Security itself answers /login and /logout. */
@RestController
class SessionController {

    private final UserAccountRepository accounts;

    SessionController(UserAccountRepository accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/csrf")
    CsrfToken csrf(CsrfToken token) {
        return token;
    }

    @GetMapping("/me")
    CurrentUser me(Authentication user) {
        List<String> roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring("ROLE_".length()))
                .sorted()
                .toList();
        // The name is the user ID, see AccountUserDetailsService
        String email = accounts.findById(Long.parseLong(user.getName())).orElseThrow().email();
        return new CurrentUser(email, roles);
    }

    record CurrentUser(String email, List<String> roles) {
    }
}