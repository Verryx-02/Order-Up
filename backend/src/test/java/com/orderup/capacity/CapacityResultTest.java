package com.orderup.capacity;

import com.orderup.capacity.CapacityProblem.DishLimitExceeded;
import com.orderup.capacity.CapacityProblem.SlotFull;
import com.orderup.capacity.CapacityProblem.SlotNotOffered;
import com.orderup.capacity.CapacityProblem.SlotStarted;
import com.orderup.capacity.CapacityResult.NotReserved;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** What {@link CapacityResult} guarantees to availability, which calls capacity. */
class CapacityResultTest {

    /** A refusal without a reason would be a bug: the customer would not know whether to change the slot or a dish. */
    @Test
    void notReservedMustNameAProblem() {
        List<CapacityProblem> none = List.of();

        assertThatThrownBy(() -> new NotReserved(none)).isInstanceOf(IllegalArgumentException.class);
    }

    /**
     * The result keeps its own copy: emptying the list that created it must not empty the result.
     *
     * <p>The list has one problem of each kind, because a refusal can report several together.
     */
    @Test
    void notReservedDoesNotChangeWithTheOriginalList() {
        List<CapacityProblem> expected = List.of(
                new SlotNotOffered(1), new SlotFull(2), new SlotStarted(3), new DishLimitExceeded(4, 3, 2));
        var problems = new ArrayList<>(expected);
        var result = new NotReserved(problems);

        problems.clear();

        assertThat(result.problems()).isEqualTo(expected);
    }
}
