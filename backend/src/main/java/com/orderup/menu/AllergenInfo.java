package com.orderup.menu;

import java.util.Set;

/**
 * What the restaurant declared about the allergens of a dish or of an option.
 *
 * <p>"No allergens" and "we do not know" are two different types, because confusing them can hurt someone. The
 * assistant must never deduce that a dish is safe from missing information.
 *
 * <p>Sealed: a switch must handle both cases to compile.
 */
public sealed interface AllergenInfo {

    /** The restaurant checked. An empty set means that there are no allergens. */
    record Declared(Set<Allergen> allergens) implements AllergenInfo {

        public Declared {
            allergens = Set.copyOf(allergens);
        }
    }

    /** Nobody filled in the information yet: show it as unknown, never as safe. */
    record NotDeclared() implements AllergenInfo {
    }
}
