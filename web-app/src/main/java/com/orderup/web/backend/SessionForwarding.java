package com.orderup.web.backend;

import java.io.IOException;

import jakarta.servlet.http.Cookie;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.WebUtils;

/** Passes the session cookie from the browser to the backend, and back (TDR 0016). */
class SessionForwarding implements ClientHttpRequestInterceptor {

    private static final String SESSION_COOKIE = "SESSION";

    @Override
    public ClientHttpResponse intercept(HttpRequest toBackend, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        var browser = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();

        Cookie session = WebUtils.getCookie(browser.getRequest(), SESSION_COOKIE);
        if (session != null) {
            toBackend.getHeaders().add(HttpHeaders.COOKIE, SESSION_COOKIE + "=" + session.getValue());
        }

        ClientHttpResponse fromBackend = execution.execute(toBackend, body);

        for (String cookie : fromBackend.getHeaders().getOrEmpty(HttpHeaders.SET_COOKIE)) {
            browser.getResponse().addHeader(HttpHeaders.SET_COOKIE, cookie);
        }
        return fromBackend;
    }
}