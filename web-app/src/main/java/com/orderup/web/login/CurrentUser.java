package com.orderup.web.login;

import java.util.List;

/** The person who is logged in. */
public record CurrentUser(List<String> roles) {
}