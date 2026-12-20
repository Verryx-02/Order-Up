package com.orderup.web.menu;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(MenuController.class)
@Import(FakeMenuClient.class)
class MenuControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @Test
    void menuPageShowsTheDishesFromTheMenuClient() {
        assertThat(mvc.get().uri("/menu"))
                .hasStatusOk()
                .bodyText()
                .contains("Margherita pizza", "8.50 €");
    }
}