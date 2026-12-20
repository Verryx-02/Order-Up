package com.orderup.web.menu;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class FakeMenuClient implements MenuClient {

    @Override
    public List<Dish> getDishes() {
        return List.of(
                new Dish("Margherita pizza", new BigDecimal("8.50")),
                new Dish("Vegetable soup", new BigDecimal("5.90")),
                new Dish("Tiramisu", new BigDecimal("4.20")));
    }
}