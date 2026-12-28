package com.orderup.menu;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PricedDishTest {

    static final BigDecimal BASE_PRICE = new BigDecimal("8.00");
    static final PricedOption LARGE = new PricedOption(11, "Large", new BigDecimal("3.00"));
    static final PricedOption EXTRA_MOZZARELLA = new PricedOption(12, "Extra mozzarella", new BigDecimal("1.50"));
    static final PricedOption SMALL = new PricedOption(13, "Small", new BigDecimal("-2.00"));

    @Test
    void withoutOptionsThePriceIsTheBasePrice() {
        assertThat(margherita(List.of()).price()).isEqualTo(new BigDecimal("8.00"));
    }

    @Test
    void thePriceIncludesEveryOption() {
        assertThat(margherita(List.of(LARGE, EXTRA_MOZZARELLA)).price()).isEqualTo(new BigDecimal("12.50"));
    }

    @Test
    void anOptionCanLowerThePrice() {
        assertThat(margherita(List.of(SMALL)).price()).isEqualTo(new BigDecimal("6.00"));
    }

    @Test
    void thePriceDoesNotChangeWithTheOriginalList() {
        var options = new ArrayList<>(List.of(LARGE));
        var dish = margherita(options);

        options.add(EXTRA_MOZZARELLA);

        assertThat(dish.price()).isEqualTo(new BigDecimal("11.00"));
    }

    static PricedDish margherita(List<PricedOption> options) {
        return new PricedDish(1, "Margherita", BASE_PRICE, options);
    }
}
