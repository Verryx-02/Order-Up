package com.orderup.menu.core;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.orderup.menu.ChoiceProblem;
import com.orderup.menu.ChoiceProblem.DishNotOnMenu;
import com.orderup.menu.ChoiceProblem.OptionNotOffered;
import com.orderup.menu.ChoiceProblem.OptionsNotCompatible;
import com.orderup.menu.ChoiceResult;
import com.orderup.menu.ChoiceResult.Invalid;
import com.orderup.menu.ChoiceResult.Valid;
import com.orderup.menu.Dish;
import com.orderup.menu.DishChoice;
import com.orderup.menu.DishChoiceChecker;
import com.orderup.menu.DishOption;
import com.orderup.menu.OptionGroup;
import com.orderup.menu.PricedDish;
import com.orderup.menu.PricedOption;

/** The rules on the options, in one place: the menu page, the cart and the assistant get the same answer. */
public class MenuChoiceChecker implements DishChoiceChecker {

    private final DishRepository dishes;

    public MenuChoiceChecker(DishRepository dishes) {
        this.dishes = dishes;
    }

    @Override
    public ChoiceResult check(DishChoice choice) {
        return dishes.findById(choice.dishId())
                .map(dish -> check(dish, choice.optionIds()))
                .orElseGet(() -> new Invalid(List.of(new DishNotOnMenu(choice.dishId()))));
    }

    /** For who already has the dish: the answer is about this dish, even if the manager is changing the menu now. */
    public static ChoiceResult check(Dish dish, Set<Long> optionIds) {
        List<ChoiceProblem> problems = Stream.concat(notOffered(dish, optionIds), tooMany(dish, optionIds)).toList();
        if (!problems.isEmpty()) {
            return new Invalid(problems);
        }
        List<PricedOption> options = dish.optionGroups().stream()
                .flatMap(group -> chosen(group, optionIds))
                .map(option -> new PricedOption(option.id(), option.name(), option.priceDifference()))
                .toList();
        return new Valid(new PricedDish(dish.id(), dish.name(), dish.price(), options));
    }

    private static Stream<ChoiceProblem> notOffered(Dish dish, Set<Long> optionIds) {
        Set<Long> offered = dish.optionGroups().stream()
                .flatMap(group -> group.options().stream())
                .map(DishOption::id)
                .collect(Collectors.toSet());
        // Sorted, because a set has no order: the same choice always gets the same answer
        return optionIds.stream().filter(id -> !offered.contains(id)).sorted().map(OptionNotOffered::new);
    }

    private static Stream<ChoiceProblem> tooMany(Dish dish, Set<Long> optionIds) {
        return dish.optionGroups().stream()
                .filter(group -> group.maxChoices() != null)
                .filter(group -> chosen(group, optionIds).count() > group.maxChoices())
                .map(group -> chosen(group, optionIds).map(DishOption::id).collect(Collectors.toSet()))
                .map(OptionsNotCompatible::new);
    }

    static Stream<DishOption> chosen(OptionGroup group, Set<Long> optionIds) {
        return group.options().stream().filter(option -> optionIds.contains(option.id()));
    }
}
