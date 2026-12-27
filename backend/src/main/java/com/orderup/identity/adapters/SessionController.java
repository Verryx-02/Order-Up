package com.orderup.identity.adapters;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Tells the clients who is logged in. Spring Security itself answers /login and /logout. */
@RestController
class SessionController {

    @GetMapping("/csrf")
    CsrfToken csrf(CsrfToken token) {
        return token;
    }

    /** Only the roles, which are already in the session. The email stays in the database (TDR 0020). */
    @GetMapping("/me")
    CurrentUser me(Authentication user) {
        List<String> roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring("ROLE_".length()))
                .sorted()
                .toList();
        return new CurrentUser(roles);
    }

    record CurrentUser(List<String> roles) {
    }
}