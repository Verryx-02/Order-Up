package com.orderup.menu;

/**
 * Says if a choice is allowed and what it costs. Used by ordering for the cart and the checkout, and by assistant to
 * check what the LLM proposes.
 */
public interface DishChoices {

    /**
     * Checks the options and returns the current price of one portion.
     *
     * <p>It does not say whether the dish can be prepared now: that is the job of availability.
     */
    // The price can change while the dish is in the cart. At checkout ordering calls this again, and the customer
    // must confirm if the price is different from the one shown before
    ChoiceResult check(DishChoice choice);
}
