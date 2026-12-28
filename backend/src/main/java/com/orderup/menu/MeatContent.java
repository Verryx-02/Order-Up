package com.orderup.menu;

/**
 * Whether a dish or an option contains meat. Fish and seafood count as meat, because many people who ask for "no meat"
 * are vegetarian.
 */
// An enum, unlike the options: the validator of the assistant must understand these values (ADR 0006). The manager only
// chooses one for each dish. The same holds for Spiciness and ServingTemperature
public enum MeatContent {
    MEAT_FREE,
    CONTAINS_MEAT,
    /** Nobody filled it in yet: show it as unknown, never as meat-free. */
    NOT_DECLARED
}
