package com.orderup.availability;

import com.orderup.availability.AvailabilityProblem.ChoiceNotAllowed;
import com.orderup.availability.AvailabilityProblem.DishUnavailable;
import com.orderup.availability.AvailabilityProblem.NotEnoughPortions;
import com.orderup.availability.AvailabilityProblem.SlotClosed;
import com.orderup.availability.AvailabilityProblem.SlotFull;
import com.orderup.availability.AvailabilityProblem.SlotNotOffered;
import com.orderup.availability.AvailabilityResult.NotReserved;
import com.orderup.menu.DishChoice;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** What {@link AvailabilityResult} guarantees to ordering, which calls availability. */
class AvailabilityResultTest {

    /** A refusal without a reason would be a bug: ordering could not tell the customer what to change. */
    @Test
    void notReservedMustNameAProblem() {
        List<AvailabilityProblem> none = List.of();

        assertThatThrownBy(() -> new NotReserved(none)).isInstanceOf(IllegalArgumentException.class);
    }

    /**
     * The result keeps its own copy: emptying the list that created it must not empty the result.
     *
     * <p>The list has one problem of each kind, because a refusal can report several together.
     */
    @Test
    void notReservedDoesNotChangeWithTheOriginalList() {
        var margherita = new DishChoice(1, Set.of());
        var removedDish = new DishChoice(4, Set.of());
        List<AvailabilityProblem> expected = List.of(
                new ChoiceNotAllowed(removedDish), new NotEnoughPortions(margherita, 3, 2),
                new DishUnavailable(2), new SlotNotOffered(1), new SlotFull(2), new SlotClosed(3));
        var problems = new ArrayList<>(expected);
        var result = new NotReserved(problems);

        problems.clear();

        assertThat(result.problems()).isEqualTo(expected);
    }
}
