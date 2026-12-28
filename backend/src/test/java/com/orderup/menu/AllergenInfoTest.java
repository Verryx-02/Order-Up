package com.orderup.menu;

import com.orderup.menu.AllergenInfo.Declared;
import com.orderup.menu.AllergenInfo.NotDeclared;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class AllergenInfoTest {

    @Test
    void noAllergensIsNotTheSameAsNotDeclared() {
        AllergenInfo noAllergens = new Declared(Set.of());

        assertThat(noAllergens).isNotEqualTo(new NotDeclared());
    }

    @Test
    void theDeclarationDoesNotChangeWithTheOriginalSet() {
        var allergens = EnumSet.of(Allergen.MILK);
        var declared = new Declared(allergens);

        allergens.clear();

        assertThat(declared.allergens()).isEqualTo(Set.of(Allergen.MILK));
    }
}
