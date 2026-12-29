package com.orderup.web.backend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/** What the user sees when they are not logged in, have the wrong role, or the backend does not answer. Applies to every page. */
@ControllerAdvice
class BackendErrors {

    private static final Logger LOG = LoggerFactory.getLogger(BackendErrors.class);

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

    @ExceptionHandler(RestClientException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    String backendDoesNotAnswer(RestClientException problem, Model model) {
        LOG.warn("The backend gave no usable answer: {}", reasonOf(problem));
        model.addAttribute("message", "Order Up is not available right now. Please try again in a few minutes.");
        return "problem";
    }

    /** Shows only the kind of problem. The full message can contain the answer of the backend, and so personal data. */
    private static String reasonOf(RestClientException problem) {
        if (problem instanceof RestClientResponseException answer) {
            return answer.getStatusCode().toString();
        }
        Throwable reason = problem.getCause() == null ? problem : problem.getCause();
        return reason.getClass().getSimpleName();
    }
}