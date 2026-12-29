package com.orderup.menu;

import java.util.List;

/**
 * The answer to {@link DishChoiceChecker#check}.
 *
 * <p>Sealed: a switch must handle both cases to compile.
 */
public sealed interface ChoiceResult {

    /** The choice is allowed. */
    record Valid(PricedDish dish) implements ChoiceResult {
    }

    /**
     * The choice is not allowed.
     *
     * @param problems everything that is wrong, not only the first problem found
     */
    record Invalid(List<ChoiceProblem> problems) implements ChoiceResult {

        public Invalid {
            if (problems.isEmpty()) {
                throw new IllegalArgumentException("Invalid must say what is wrong");
            }
            problems = List.copyOf(problems);
        }
    }
}
