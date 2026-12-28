package com.orderup.inventory;

import java.util.List;

/** Which ingredients exist. Used by menu to write the recipes. */
public interface IngredientCatalog {

    /** Returns every ingredient with its unit. */
    // No quantities here: menu never reads the stock levels (ADR 0008)
    List<Ingredient> findAll();
}
