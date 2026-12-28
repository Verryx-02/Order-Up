package com.orderup.menu;

import com.orderup.menu.AllergenInfo.Declared;
import com.orderup.menu.AllergenInfo.NotDeclared;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/** Checks that missing information about the allergens is never confused with "no allergens". */
class AllergenInfoTest {

    /**
     * "The restaurant checked and there are none" and "nobody checked" must stay different: treating the second as the
     * first could hurt someone with an allergy.
     */
    @Test
    void noAllergensIsNotTheSameAsNotDeclared() {
        AllergenInfo noAllergens = new Declared(Set.of());

        assertThat(noAllergens).isNotEqualTo(new NotDeclared());
    }

    /**
     * The declaration keeps its own copy: emptying the set that created it must not make the dish look free of
     * allergens.
     */
    @Test
    void theDeclarationDoesNotChangeWithTheOriginalSet() {
        var allergens = EnumSet.of(Allergen.MILK);
        var declared = new Declared(allergens);

        allergens.clear();

        assertThat(declared.allergens()).isEqualTo(Set.of(Allergen.MILK));
    }
}
