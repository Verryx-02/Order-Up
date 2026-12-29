package com.orderup.availability;

import java.util.Map;
import java.util.Set;

import com.orderup.menu.DishChoice;

/** How many portions customers can still order. Used by assistant, which can read them but not reserve them. */
public interface PortionsLeft {

    /**
     * Returns how many portions of each choice we can still prepare: the lowest number that the ingredients and the
     * dish limit allow, or zero if the staff marked the dish as unavailable.
     *
     * <p><b>Each choice is counted alone.</b> Dishes share ingredients, so the numbers cannot be added together: with
     * mozzarella for 5 pizzas, both margherita and calzone have 5 portions left, but not 5 each.
     *
     * <p>The answer can be out of date a moment later: only {@link OrderReservationService#reserve} decides whether an
     * order fits.
     *
     * @return one entry for each requested choice, zero when nothing is left
     * @throws IllegalArgumentException if menu does not allow a choice: the caller checks it first with menu
     */
    // Many choices in one call, because the menu page needs all the dishes together
    Map<DishChoice, Integer> of(Set<DishChoice> choices);
}
