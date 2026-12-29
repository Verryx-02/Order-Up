package com.orderup.web.login;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;

@Controller
public class LoginController {

    private final LoginClient loginClient;

    public LoginController(LoginClient loginClient) {
        this.loginClient = loginClient;
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("csrfToken", loginClient.getCsrfToken());
        return "login";
    }

    @PostMapping("/login")
    public String logIn(@RequestParam String email, @RequestParam String password, @RequestParam String csrfToken) {
        // Already logged in, for example in another tab
        if (loginClient.getCurrentUser().isPresent()) {
            return "redirect:/";
        }
        return switch (loginClient.logIn(email, password, csrfToken)) {
            case LOGGED_IN -> "redirect:/";
            case WRONG_EMAIL_OR_PASSWORD -> "redirect:/login?error";
            case TOO_MANY_LOGINS -> "redirect:/login?busy";
            case EMAIL_MUST_WAIT -> "redirect:/login?wait";
        };
    }

    @PostMapping("/logout")
    public String logOut(@RequestParam String csrfToken) {
        loginClient.logOut(csrfToken);
        return "redirect:/login";
    }

    /** On these pages, "forbidden" only means that the page is too old: its CSRF token is not valid any more. */
    @ExceptionHandler(HttpClientErrorException.Forbidden.class)
    public String pageIsTooOld() {
        return "redirect:/login?expired";
    }

    /** The part of the header that says who is logged in. The layout loads it with htmx. */
    @GetMapping("/account")
    public String account(Model model) {
        Optional<CurrentUser> user = loginClient.getCurrentUser();
        if (user.isPresent()) {
            model.addAttribute("user", user.get());
            model.addAttribute("csrfToken", loginClient.getCsrfToken());
        }
        return "account";
    }
}