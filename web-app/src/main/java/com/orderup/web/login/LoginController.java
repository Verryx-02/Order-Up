package com.orderup.web.login;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
        return loginClient.logIn(email, password, csrfToken) ? "redirect:/" : "redirect:/login?error";
    }

    @PostMapping("/logout")
    public String logOut(@RequestParam String csrfToken) {
        loginClient.logOut(csrfToken);
        return "redirect:/login";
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