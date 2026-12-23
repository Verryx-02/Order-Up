package com.orderup.web.backend;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

/** What the user sees when they are not logged in, have the wrong role, or the backend does not answer. Applies to every page. */
@ControllerAdvice
class BackendErrors {

    @ExceptionHandler(HttpClientErrorException.Unauthorized.class)
    String notLoggedIn() {
        return "redirect:/login";
    }

    @ExceptionHandler(HttpClientErrorException.Forbidden.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    String wrongRole(Model model) {
        model.addAttribute("message", "You cannot open this page. It is reserved for another role.");
        return "problem";
    }

    @ExceptionHandler({HttpServerErrorException.class, ResourceAccessException.class})
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    String backendDoesNotAnswer(Model model) {
        model.addAttribute("message", "Order Up is not available right now. Please try again in a few minutes.");
        return "problem";
    }
}