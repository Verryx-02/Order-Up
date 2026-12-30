package com.orderup.menu.adapters;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.orderup.menu.Allergen;
import com.orderup.menu.AllergenInfo;
import com.orderup.menu.AllergenInfo.Declared;
import com.orderup.menu.AllergenInfo.NotDeclared;
import com.orderup.menu.Dish;
import com.orderup.menu.DishOption;
import com.orderup.menu.MeatContent;
import com.orderup.menu.OptionGroup;
import com.orderup.menu.ServingTemperature;
import com.orderup.menu.Spiciness;

/** A dish as the clients read it. A copy of Dish, so that a change inside the backend does not change the API. */
record DishJson(long id, String name, String description, BigDecimal price, List<String> ingredients,
                AllergensJson allergens, MeatContent meat, Spiciness spiciness, ServingTemperature temperature,
                List<OptionGroupJson> optionGroups) {

    static DishJson of(Dish dish) {
        return new DishJson(dish.id(), dish.name(), dish.description(), dish.price(), dish.ingredients(),
                AllergensJson.of(dish.allergens()), dish.meat(), dish.spiciness(), dish.temperature(),
                dish.optionGroups().stream().map(OptionGroupJson::of).toList());
    }

    /** Not declared: there is no list at all. A client that does not check fails, instead of reading "none". */
    record AllergensJson(boolean declared, @JsonInclude(JsonInclude.Include.NON_NULL) List<Allergen> contains) {

        static AllergensJson of(AllergenInfo info) {
            return switch (info) {
                case Declared(var allergens) -> new AllergensJson(true, allergens.stream().sorted().toList());
                case NotDeclared() -> new AllergensJson(false, null);
            };
        }
    }

    /** A maximum of null means no limit. */
    record OptionGroupJson(long id, String name, Integer maxChoices, String defaultName, List<OptionJson> options) {

        static OptionGroupJson of(OptionGroup group) {
            return new OptionGroupJson(group.id(), group.name(), group.maxChoices(), group.defaultName(),
                    group.options().stream().map(OptionJson::of).toList());
        }
    }

    record OptionJson(long id, String name, BigDecimal priceDifference, AllergensJson addedAllergens,
                      MeatContent addedMeat) {

        static OptionJson of(DishOption option) {
            return new OptionJson(option.id(), option.name(), option.priceDifference(),
                    AllergensJson.of(option.addedAllergens()), option.addedMeat());
        }
    }
}
