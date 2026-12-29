package com.orderup.menu;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/** Checks when two choices are the same, and that a choice never changes. */
class DishChoiceTest {

    /**
     * "Large, extra mozzarella" and "extra mozzarella, large" are the same choice.
     *
     * <p>Availability uses choices as the keys of a map: the same choice must always be the same key, or its portions
     * would be counted separately.
     */
    @Test
    void theOrderOfTheOptionsDoesNotMatter() {
        var largeThenMozzarella = new DishChoice(1, new LinkedHashSet<>(List.of(11L, 12L)));
        var mozzarellaThenLarge = new DishChoice(1, new LinkedHashSet<>(List.of(12L, 11L)));

        assertThat(largeThenMozzarella).isEqualTo(mozzarellaThenLarge);
    }

    /** The choice keeps its own copy of the options. A key that changes can no longer be found in its map. */
    @Test
    void theChoiceDoesNotChangeWithTheOriginalSet() {
        var options = new HashSet<>(Set.of(11L, 12L));
        var choice = new DishChoice(1, options);

        options.clear();

        assertThat(choice.optionIds()).isEqualTo(Set.of(11L, 12L));
    }
}
