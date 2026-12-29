package com.orderup.menu;

/**
 * Says whether a choice is allowed and what it costs. Used by ordering for the cart and the checkout, and by assistant
 * to check what the LLM proposes.
 */
public interface DishChoiceChecker {

    /**
     * Checks the dish and its options, and returns the current price of one portion or everything that is wrong.
     *
     * <p>It does not say whether the dish can be prepared now: that is the job of availability. A dish that the staff
     * marked as unavailable is still a valid choice here.
     *
     * <p>For ordering: the price can change while the dish is in the cart. Call this again at checkout, and ask the
     * customer to confirm if the price is different from the one shown before.
     */
    ChoiceResult check(DishChoice choice);
}
