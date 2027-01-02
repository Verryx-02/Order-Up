package com.orderup.menu.core;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.orderup.menu.Allergen;
import com.orderup.menu.AllergenInfo;
import com.orderup.menu.AllergenInfo.Declared;
import com.orderup.menu.AllergenInfo.NotDeclared;
import com.orderup.menu.Dish;
import com.orderup.menu.DishOption;
import com.orderup.menu.MeatContent;

/**
 * The allergens and the meat of a dish together with the chosen options. An option only adds: it never makes a dish
 * safe or meat-free.
 *
 * @param knownAllergens    all the allergens, but only if they are declared. Otherwise there can be others
 * @param allergensDeclared false if the dish or a chosen option does not declare its allergens
 */
public record ChoiceContents(Set<Allergen> knownAllergens, boolean allergensDeclared, MeatContent meat) {

    public ChoiceContents {
        knownAllergens = Set.copyOf(knownAllergens);
    }

    /** Only for a choice that is allowed: it ignores the options that the dish does not offer. */
    public static ChoiceContents of(Dish dish, Set<Long> optionIds) {
        List<DishOption> options = dish.optionGroups().stream()
                .flatMap(group -> MenuChoiceChecker.chosen(group, optionIds))
                .toList();
        List<AllergenInfo> allergens = Stream.concat(
                Stream.of(dish.allergens()), options.stream().map(DishOption::addedAllergens)).toList();
        List<MeatContent> meat = Stream.concat(
                Stream.of(dish.meat()), options.stream().map(DishOption::addedMeat)).toList();
        return new ChoiceContents(
                allergens.stream().flatMap(ChoiceContents::known).collect(Collectors.toSet()),
                allergens.stream().allMatch(Declared.class::isInstance),
                together(meat));
    }

    private static Stream<Allergen> known(AllergenInfo info) {
        return switch (info) {
            case Declared(var allergens) -> allergens.stream();
            case NotDeclared() -> Stream.empty();
        };
    }

    /** Meat in one part is certain, whatever the others say. Meat-free needs every part to declare it. */
    private static MeatContent together(List<MeatContent> parts) {
        if (parts.contains(MeatContent.CONTAINS_MEAT)) {
            return MeatContent.CONTAINS_MEAT;
        }
        return parts.contains(MeatContent.NOT_DECLARED) ? MeatContent.NOT_DECLARED : MeatContent.MEAT_FREE;
    }
}
