package com.orderup.inventory;

import com.orderup.inventory.ReservationResult.NotEnough;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** What {@link ReservationResult} guarantees to availability, which calls inventory. */
class ReservationResultTest {

    static final Shortage MOZZARELLA = new Shortage(1, new BigDecimal("300"), new BigDecimal("200"));
    static final Shortage BASIL = new Shortage(2, new BigDecimal("10"), BigDecimal.ZERO);

    /** A refusal without a reason would be a bug: availability could not say which dishes are affected. */
    @Test
    void notEnoughMustNameAnIngredient() {
        List<Shortage> none = List.of();

        assertThatThrownBy(() -> new NotEnough(none)).isInstanceOf(IllegalArgumentException.class);
    }

    /**
     * The result keeps its own copy: emptying the list that created it must not empty the result.
     *
     * <p>The result has two shortages, because a refusal can report several together.
     */
    @Test
    void notEnoughDoesNotChangeWithTheOriginalList() {
        var shortages = new ArrayList<>(List.of(MOZZARELLA, BASIL));
        var result = new NotEnough(shortages);

        shortages.clear();

        assertThat(result.shortages()).containsExactly(MOZZARELLA, BASIL);
    }
}
