package com.orderup.menu.core;

import java.util.Optional;

import com.orderup.menu.Dish;
import com.orderup.menu.MenuCatalog;

/**
 * What the menu needs from the database. An adapter implements it.
 *
 * <p>It is also the {@link MenuCatalog} of the other modules, because reading all the dishes is the same for everybody.
 * The dishes, their groups and their options are in the order that the manager chose.
 */
public interface DishRepository extends MenuCatalog {

    /** Returns nothing if the dish is not on the menu, or no longer. */
    Optional<Dish> findById(long dishId);
}
