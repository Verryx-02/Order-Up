package com.orderup.menu.adapters;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.orderup.menu.Allergen;
import com.orderup.menu.ChoiceProblem;
import com.orderup.menu.ChoiceProblem.DishNotOnMenu;
import com.orderup.menu.ChoiceProblem.OptionNotOffered;
import com.orderup.menu.ChoiceProblem.OptionsNotCompatible;
import com.orderup.menu.ChoiceResult;
import com.orderup.menu.ChoiceResult.Invalid;
import com.orderup.menu.ChoiceResult.Valid;
import com.orderup.menu.Dish;
import com.orderup.menu.MeatContent;
import com.orderup.menu.core.ChoiceContents;

/**
 * The options that the customer chose, and what one portion costs and contains with them.
 *
 * <p>The price, the allergens and the meat are null if the choice is not allowed: the problems say why.
 */
record ChoiceJson(List<Long> optionIds, BigDecimal price, ChoiceAllergensJson allergens, MeatContent meat,
                  List<ProblemJson> problems) {

    static ChoiceJson of(Dish dish, Set<Long> optionIds, ChoiceResult result) {
        return switch (result) {
            case Valid(var priced) -> {
                ChoiceContents contents = ChoiceContents.of(dish, optionIds);
                yield new ChoiceJson(sorted(optionIds), priced.price(), ChoiceAllergensJson.of(contents),
                        contents.meat(), List.of());
            }
            case Invalid(var problems) -> new ChoiceJson(sorted(optionIds), null, null, null,
                    problems.stream().map(ProblemJson::of).toList());
        };
    }

    // A set has no order: sorted, the same choice always gets the same answer
    private static List<Long> sorted(Set<Long> optionIds) {
        return optionIds.stream().sorted().toList();
    }

    /**
     * Not declared: the list is called "known" and there is no "contains". A client that does not check fails, instead
     * of reading a complete list.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record ChoiceAllergensJson(boolean declared, List<Allergen> contains, List<Allergen> known) {

        static ChoiceAllergensJson of(ChoiceContents contents) {
            List<Allergen> allergens = contents.knownAllergens().stream().sorted().toList();
            return contents.allergensDeclared()
                    ? new ChoiceAllergensJson(true, allergens, null)
                    : new ChoiceAllergensJson(false, null, allergens);
        }
    }

    record ProblemJson(ProblemType type, List<Long> optionIds) {

        static ProblemJson of(ChoiceProblem problem) {
            return switch (problem) {
                case OptionNotOffered(var optionId) ->
                        new ProblemJson(ProblemType.OPTION_NOT_OFFERED, List.of(optionId));
                case OptionsNotCompatible(var optionIds) ->
                        new ProblemJson(ProblemType.OPTIONS_NOT_COMPATIBLE, sorted(optionIds));
                case DishNotOnMenu(var dishId) ->
                        throw new IllegalArgumentException("Dish " + dishId + " does not exist: the answer is 404");
            };
        }
    }

    enum ProblemType {
        OPTION_NOT_OFFERED, OPTIONS_NOT_COMPATIBLE
    }
}
