package fixtures.brokenmodules.inventory;

import fixtures.brokenmodules.capacity.internal.SlotCalculator;

/** Breaks the rule on purpose: the fake inventory module uses an internal class of capacity. */
public class StockService {

    // A field, not just an import: imports vanish when Java compiles, and Modulith reads compiled classes
    private SlotCalculator calculator;
}
