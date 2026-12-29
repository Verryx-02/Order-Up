package com.orderup.menu;

import com.orderup.menu.ChoiceProblem.DishNotOnMenu;
import com.orderup.menu.ChoiceProblem.OptionNotOffered;
import com.orderup.menu.ChoiceProblem.OptionsNotCompatible;
import com.orderup.menu.ChoiceResult.Invalid;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** What {@link ChoiceResult} and its problems guarantee to ordering and assistant, which check the choices. */
class ChoiceResultTest {

    /** A refusal without a reason would be a bug: the customer would not know what to change. */
    @Test
    void invalidMustNameAProblem() {
        List<ChoiceProblem> none = List.of();

        assertThatThrownBy(() -> new Invalid(none)).isInstanceOf(IllegalArgumentException.class);
    }

    /** The result keeps its own copy: emptying the list that created it must not empty the result. */
    @Test
    void invalidDoesNotChangeWithTheOriginalList() {
        List<ChoiceProblem> expected = List.of(new DishNotOnMenu(1), new OptionNotOffered(27));
        var problems = new ArrayList<>(expected);
        var result = new Invalid(problems);

        problems.clear();

        assertThat(result.problems()).isEqualTo(expected);
    }

    /** The problem keeps its own copy of the options, for example two sizes chosen together. */
    @Test
    void incompatibleOptionsDoNotChangeWithTheOriginalSet() {
        var twoSizes = new HashSet<>(Set.of(11L, 13L));
        var problem = new OptionsNotCompatible(twoSizes);

        twoSizes.clear();

        assertThat(problem.optionIds()).isEqualTo(Set.of(11L, 13L));
    }
}
