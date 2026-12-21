package com.orderup.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(HomeController.class)
class HomeControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @Test
    void homePageUsesTheSharedLayout() {
        assertThat(mvc.get().uri("/"))
                .hasStatusOk()
                .bodyText()
                .contains("<title>Home · Order Up</title>", "Welcome to Order Up",
                        "Order Up · Advanced Software Engineering", "/js/htmx.min.js");
    }

    @Test
    void htmxIsServedToTheBrowser() {
        assertThat(mvc.get().uri("/js/htmx.min.js"))
                .hasStatusOk();
    }
}