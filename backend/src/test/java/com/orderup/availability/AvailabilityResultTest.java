package com.orderup.availability;

import com.orderup.availability.AvailabilityProblem.DishUnavailable;
import com.orderup.availability.AvailabilityProblem.NotEnoughPortions;
import com.orderup.availability.AvailabilityProblem.SlotFull;
import com.orderup.availability.AvailabilityProblem.SlotNotOffered;
import com.orderup.availability.AvailabilityProblem.SlotStarted;
import com.orderup.availability.AvailabilityResult.NotReserved;
import com.orderup.menu.DishChoice;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AvailabilityResultTest {

    @Test
    void notReservedMustNameAProblem() {
        List<AvailabilityProblem> none = List.of();

        assertThatThrownBy(() -> new NotReserved(none)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void notReservedDoesNotChangeWithTheOriginalList() {
        var margherita = new DishChoice(1, Set.of());
        List<AvailabilityProblem> expected = List.of(
                new NotEnoughPortions(margherita, 3, 2), new DishUnavailable(2),
                new SlotNotOffered(1), new SlotFull(2), new SlotStarted(3));
        var problems = new ArrayList<>(expected);
        var result = new NotReserved(problems);

        problems.clear();

        assertThat(result.problems()).isEqualTo(expected);
    }
}
