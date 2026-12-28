package com.orderup.menu;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DishChoiceTest {

    // Availability uses choices as the keys of a map: the same choice must always be the same key
    @Test
    void theOrderOfTheOptionsDoesNotMatter() {
        var largeThenMozzarella = new DishChoice(1, new LinkedHashSet<>(List.of(11L, 12L)));
        var mozzarellaThenLarge = new DishChoice(1, new LinkedHashSet<>(List.of(12L, 11L)));

        assertThat(largeThenMozzarella).isEqualTo(mozzarellaThenLarge);
    }

    @Test
    void theChoiceDoesNotChangeWithTheOriginalSet() {
        var options = new HashSet<>(Set.of(11L, 12L));
        var choice = new DishChoice(1, options);

        options.clear();

        assertThat(choice.optionIds()).isEqualTo(Set.of(11L, 12L));
    }
}
