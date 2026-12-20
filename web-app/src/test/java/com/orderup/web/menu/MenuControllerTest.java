package com.orderup.web.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(MenuController.class)
class MenuControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private MenuClient menuClient;

    @Test
    void menuPageShowsTheDishesFromTheMenuClient() {
        given(menuClient.getDishes())
                .willReturn(List.of(new Dish("Test dish", new BigDecimal("9.99"))));

        assertThat(mvc.get().uri("/menu"))
                .hasStatusOk()
                .bodyText()
                .contains("Test dish", "9.99 €");
    }
}