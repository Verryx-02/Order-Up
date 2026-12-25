package com.orderup;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Wrong on purpose: it checks that a failed test blocks the merge. Never merge it. */
class BrokenOnPurposeTest {

    @Test
    void failsOnPurpose() {
        assertThat(1 + 1).isEqualTo(3);
    }
}
