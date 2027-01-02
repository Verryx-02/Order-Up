package com.orderup.menu.adapters;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.orderup.menu.core.DishIngredients;

import org.springframework.stereotype.Component;

import static java.util.Map.entry;

/**
 * Temporary: the ingredients of the dishes in db/sample, found by the name of the dish. #40 replaces this class with
 * the recipes in the database.
 */
@Component
class SampleDishIngredients implements DishIngredients {

    private static final Map<String, List<String>> BY_DISH = Map.ofEntries(
            entry("Vegetable soup", List.of("carrots", "peas", "celery", "onion", "potatoes", "olive oil")),
            entry("Arancini", List.of(
                    "rice", "beef", "peas", "tomato", "celery", "breadcrumbs", "caciocavallo", "eggs")),
            entry("Burrata and tomatoes", List.of("burrata", "cherry tomatoes", "rocket", "basil", "olive oil")),
            entry("Margherita pizza", List.of("wheat flour", "tomato", "fior di latte", "basil", "olive oil")),
            entry("Diavola pizza", List.of("wheat flour", "tomato", "fior di latte", "spicy salami", "chilli")),
            entry("Mushroom pizza", List.of(
                    "wheat flour", "fior di latte", "champignon mushrooms", "parsley", "garlic")),
            entry("Lasagne", List.of(
                    "egg pasta", "beef", "tomato", "milk", "butter", "wheat flour", "parmesan", "celery")),
            entry("Penne all’arrabbiata", List.of("durum wheat pasta", "tomato", "garlic", "chilli", "parsley")),
            entry("Gnocchi with pesto", List.of(
                    "potatoes", "wheat flour", "basil", "cashew nuts", "pine nuts", "vegetarian hard cheese",
                    "olive oil")),
            entry("Chickpea bowl", List.of("chickpeas", "lettuce", "cherry tomatoes", "red onion", "tahini", "lemon")),
            entry("Niçoise salad", List.of(
                    "lettuce", "tuna", "eggs", "green beans", "cherry tomatoes", "olives", "mustard")),
            entry("Tiramisu", List.of("mascarpone", "eggs", "sugar", "ladyfingers", "coffee", "cocoa")),
            entry("Panna cotta with berries", List.of("cream", "sugar", "gelatine", "raspberries", "blueberries")),
            entry("Lemon sorbet", List.of("lemons", "sugar", "water")),
            entry("Iced lemon tea", List.of("water", "black tea", "lemon", "sugar", "mint")),
            entry("Sparkling water", List.of("water", "carbon dioxide")));

    private final DishJpaRepository dishes;

    SampleDishIngredients(DishJpaRepository dishes) {
        this.dishes = dishes;
    }

    @Override
    public Map<Long, List<String>> namesOf(Set<Long> dishIds) {
        Map<Long, String> dishNames = dishes.findByIdIn(dishIds).stream()
                .collect(Collectors.toMap(DishName::id, DishName::name));
        return dishIds.stream().collect(Collectors.toMap(id -> id,
                id -> BY_DISH.getOrDefault(dishNames.getOrDefault(id, "deleted"), List.of())));
    }
}
