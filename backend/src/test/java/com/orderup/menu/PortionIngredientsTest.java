package com.orderup.menu;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/** Checks that the ingredients that menu gives to availability never change after the answer is created. */
class PortionIngredientsTest {

    private final DishChoice margherita = new DishChoice(1, Set.of());
    private final DishChoice removedDish = new DishChoice(2, Set.of());

    /**
     * The answer keeps its own copy of everything, also of the quantities inside the map. If a quantity changed later,
     * availability would reserve the wrong amount.
     */
    @Test
    void theAnswerDoesNotChangeWithTheOriginalCollections() {
        var quantities = new HashMap<>(Map.of(7L, new BigDecimal("125")));
        var byChoice = new HashMap<DishChoice, Map<Long, BigDecimal>>(Map.of(margherita, quantities));
        var notAllowed = new HashSet<>(Set.of(removedDish));
        var answer = new PortionIngredients(byChoice, notAllowed);

        quantities.clear();
        byChoice.clear();
        notAllowed.clear();

        assertThat(answer.byChoice()).isEqualTo(Map.of(margherita, Map.of(7L, new BigDecimal("125"))));
        assertThat(answer.notAllowed()).isEqualTo(Set.of(removedDish));
    }
}
