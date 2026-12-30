package com.orderup.menu.core;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** The names of the ingredients in the recipe of each dish. An adapter implements it. */
public interface DishIngredients {

    /** Returns one list for each dish. An empty list means that we do not know them, not that there are none. */
    Map<Long, List<String>> namesOf(Set<Long> dishIds);
}
