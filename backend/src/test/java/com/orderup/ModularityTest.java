package com.orderup;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.core.Violations;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ModularityTest {
    @Test
    void modulesRespectTheirBoundaries() {
        // Spring Modulith treats every package directly under com.orderup
        // (the package of BackendApplication) as one module, e.g. ordering or menu.
        // A module's top-level package is its public API; its sub-packages are internal.
        //
        // verify() fails if:
        // 1. modules depend on each other in a cycle, even indirectly
        //    (ordering -> menu -> ordering);
        // 2. a module uses a class from another module's internal sub-packages
        //    (menu using com.orderup.ordering.internal.Something).
        //
        // It only reads the compiled classes: Spring and the database do not start.
        ApplicationModules.of(BackendApplication.class).verify();
    }

    @Test
    void verifyRejectsAccessToAnotherModulesInternals() {
        // Sanity check of the test above: on deliberately broken modules it must fail.
        // In the test fixture fixtures.brokenmodules, the fake inventory module
        // uses an internal class of the fake capacity module.
        // By default Modulith skips test classes, so "location -> true" includes them here.
        var brokenModules = ApplicationModules.of("fixtures.brokenmodules", location -> true);

        assertThatThrownBy(brokenModules::verify)
                .isInstanceOf(Violations.class)
                .hasMessageContaining("SlotCalculator");
    }
}
