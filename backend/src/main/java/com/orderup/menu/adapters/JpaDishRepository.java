package com.orderup.menu.adapters;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.orderup.menu.Allergen;
import com.orderup.menu.AllergenInfo;
import com.orderup.menu.AllergenInfo.Declared;
import com.orderup.menu.AllergenInfo.NotDeclared;
import com.orderup.menu.Dish;
import com.orderup.menu.DishOption;
import com.orderup.menu.OptionGroup;
import com.orderup.menu.core.DishIngredients;
import com.orderup.menu.core.DishRepository;

import org.springframework.stereotype.Component;

/** Reads the menu from PostgreSQL. */
@Component
class JpaDishRepository implements DishRepository {

    private final DishJpaRepository dishes;
    private final DishIngredients ingredients;

    JpaDishRepository(DishJpaRepository dishes, DishIngredients ingredients) {
        this.dishes = dishes;
        this.ingredients = ingredients;
    }

    @Override
    public List<Dish> findAll() {
        List<DishEntity> menu = dishes.findMenu();
        Map<Long, List<String>> names = ingredients.namesOf(
                menu.stream().map(DishEntity::getId).collect(Collectors.toSet()));
        return menu.stream().map(dish -> toDish(dish, names.get(dish.getId()))).toList();
    }

    @Override
    public Optional<Dish> findById(long dishId) {
        return dishes.findWithOptions(dishId)
                .map(dish -> toDish(dish, ingredients.namesOf(Set.of(dishId)).get(dishId)));
    }

    private static Dish toDish(DishEntity dish, List<String> ingredients) {
        return new Dish(dish.getId(), dish.getCategory().getName(), dish.getName(), dish.getDescription(),
                dish.getPrice(), ingredients, toAllergenInfo(dish.getAllergens()), dish.getMeat(),
                dish.getSpiciness(), dish.getServingTemperature(),
                dish.getOptionGroups().stream().map(JpaDishRepository::toGroup).toList());
    }

    private static OptionGroup toGroup(OptionGroupEntity group) {
        return new OptionGroup(group.getId(), group.getName(), group.getMaxChoices(), group.getDefaultName(),
                group.getOptions().stream().map(JpaDishRepository::toOption).toList());
    }

    private static DishOption toOption(DishOptionEntity option) {
        return new DishOption(option.getId(), option.getName(), option.getPriceDifference(),
                toAllergenInfo(option.getAddedAllergens()), option.getAddedMeat());
    }

    // The only place that knows what an empty column means: nobody declared the allergens, so they are unknown
    private static AllergenInfo toAllergenInfo(Set<Allergen> column) {
        return column == null ? new NotDeclared() : new Declared(column);
    }
}
