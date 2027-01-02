package com.orderup.menu.adapters;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import com.orderup.menu.Dish;
import com.orderup.menu.core.DishRepository;
import com.orderup.menu.core.MenuChoiceChecker;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** The menu for the customers, also without login. */
@RestController
class MenuController {

    private final DishRepository dishes;

    MenuController(DishRepository dishes) {
        this.dishes = dishes;
    }

    /** The dishes arrive in order, so the categories are in order too. */
    @GetMapping("/menu")
    List<CategoryJson> menu() {
        Map<String, List<DishJson>> byCategory = dishes.findAll().stream().collect(Collectors.groupingBy(
                Dish::category, LinkedHashMap::new, Collectors.mapping(DishJson::of, Collectors.toList())));
        return byCategory.entrySet().stream()
                .map(category -> new CategoryJson(category.getKey(), category.getValue()))
                .toList();
    }

    /** A choice that is not allowed is a normal answer, with the problems. Only an unknown dish is an error. */
    @GetMapping("/menu/dishes/{id}")
    ResponseEntity<DishWithChoice> dish(@PathVariable long id,
                                        @RequestParam(name = "option", defaultValue = "") List<Long> options) {
        // A form sends an empty value, here null, when the customer keeps the default of a group
        Set<Long> optionIds = options.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        return ResponseEntity.of(dishes.findById(id).map(dish -> new DishWithChoice(DishJson.of(dish),
                ChoiceJson.of(dish, optionIds, MenuChoiceChecker.check(dish, optionIds)))));
    }

    record DishWithChoice(DishJson dish, ChoiceJson choice) {
    }
}
