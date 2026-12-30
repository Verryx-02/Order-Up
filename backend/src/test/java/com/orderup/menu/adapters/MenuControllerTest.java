package com.orderup.menu.adapters;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.orderup.menu.Allergen;
import com.orderup.menu.AllergenInfo;
import com.orderup.menu.AllergenInfo.Declared;
import com.orderup.menu.AllergenInfo.NotDeclared;
import com.orderup.menu.Dish;
import com.orderup.menu.DishOption;
import com.orderup.menu.MeatContent;
import com.orderup.menu.OptionGroup;
import com.orderup.menu.ServingTemperature;
import com.orderup.menu.Spiciness;
import com.orderup.menu.core.DishRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/** The JSON that the clients read. No database and no login: BrowseMenuTest and MenuAccessTest check them. */
@Tag("issue-35")
@WebMvcTest(MenuController.class)
@AutoConfigureMockMvc(addFilters = false)
class MenuControllerTest {

    private static final Dish MARGHERITA = new Dish(4, "Pizza", "Margherita pizza",
            "Tomato, fior di latte, basil and olive oil.", new BigDecimal("8.50"),
            List.of("wheat flour", "tomato", "fior di latte", "basil", "olive oil"),
            new Declared(Set.of(Allergen.MILK, Allergen.GLUTEN)), MeatContent.MEAT_FREE, Spiciness.NOT_SPICY,
            ServingTemperature.WARM, List.of(
                    new OptionGroup(41, "Size", 1, "Regular", List.of(
                            option(401, "Large", "2.50", new Declared(Set.of())))),
                    new OptionGroup(42, "Cheese", 1, "Fior di latte", List.of(
                            option(402, "Buffalo mozzarella", "2.00", new Declared(Set.of(Allergen.MILK))),
                            option(403, "Vegan cheese", "1.50", new Declared(Set.of(Allergen.SOYBEANS)))))));

    private static final String MARGHERITA_JSON = """
            {
              "id": 4,
              "name": "Margherita pizza",
              "description": "Tomato, fior di latte, basil and olive oil.",
              "price": 8.50,
              "ingredients": ["wheat flour", "tomato", "fior di latte", "basil", "olive oil"],
              "allergens": { "declared": true, "contains": ["GLUTEN", "MILK"] },
              "meat": "MEAT_FREE",
              "spiciness": "NOT_SPICY",
              "temperature": "WARM",
              "optionGroups": [
                {
                  "id": 41,
                  "name": "Size",
                  "maxChoices": 1,
                  "defaultName": "Regular",
                  "options": [
                    { "id": 401, "name": "Large", "priceDifference": 2.50, "addedAllergens": { "declared": true, "contains": [] }, "addedMeat": "MEAT_FREE" }
                  ]
                },
                {
                  "id": 42,
                  "name": "Cheese",
                  "maxChoices": 1,
                  "defaultName": "Fior di latte",
                  "options": [
                    { "id": 402, "name": "Buffalo mozzarella", "priceDifference": 2.00, "addedAllergens": { "declared": true, "contains": ["MILK"] }, "addedMeat": "MEAT_FREE" },
                    { "id": 403, "name": "Vegan cheese", "priceDifference": 1.50, "addedAllergens": { "declared": true, "contains": ["SOYBEANS"] }, "addedMeat": "MEAT_FREE" }
                  ]
                }
              ]
            }""";

    private static final Dish PANNA_COTTA = new Dish(13, "Desserts", "Panna cotta", "Set cream.",
            new BigDecimal("4.50"), List.of(), new NotDeclared(), MeatContent.NOT_DECLARED, Spiciness.NOT_SPICY,
            ServingTemperature.COLD, List.of(
                    new OptionGroup(131, "Extras", null, null, List.of(
                            option(1301, "Berries", "0.00", new NotDeclared()),
                            option(1302, "Crumble", "0.50", new Declared(Set.of(Allergen.NUTS, Allergen.GLUTEN)))))));

    private static final String PANNA_COTTA_JSON = """
            {
              "id": 13,
              "name": "Panna cotta",
              "description": "Set cream.",
              "price": 4.50,
              "ingredients": [],
              "allergens": { "declared": false },
              "meat": "NOT_DECLARED",
              "spiciness": "NOT_SPICY",
              "temperature": "COLD",
              "optionGroups": [
                {
                  "id": 131,
                  "name": "Extras",
                  "maxChoices": null,
                  "defaultName": null,
                  "options": [
                    { "id": 1301, "name": "Berries", "priceDifference": 0.00, "addedAllergens": { "declared": false }, "addedMeat": "MEAT_FREE" },
                    { "id": 1302, "name": "Crumble", "priceDifference": 0.50, "addedAllergens": { "declared": true, "contains": ["GLUTEN", "NUTS"] }, "addedMeat": "MEAT_FREE" }
                  ]
                }
              ]
            }""";

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    DishRepository dishes;

    @BeforeEach
    void fillTheMenu() {
        when(dishes.findAll()).thenReturn(List.of(MARGHERITA, PANNA_COTTA));
        when(dishes.findById(4)).thenReturn(Optional.of(MARGHERITA));
        when(dishes.findById(13)).thenReturn(Optional.of(PANNA_COTTA));
    }

    @Test
    void theMenuHasTheDishesByCategory() {
        assertThat(mvc.get().uri("/menu")).hasStatusOk().bodyJson().isStrictlyEqualTo("""
                [
                  { "category": "Pizza", "dishes": [%s] },
                  { "category": "Desserts", "dishes": [%s] }
                ]""".formatted(MARGHERITA_JSON, PANNA_COTTA_JSON));
    }

    @Test
    void anAllowedChoiceHasAPriceTheAllergensAndTheMeat() {
        assertThat(mvc.get().uri("/menu/dishes/4?option=403&option=401")).hasStatusOk().bodyJson().isStrictlyEqualTo("""
                {
                  "dish": %s,
                  "choice": {
                    "optionIds": [401, 403],
                    "price": 12.50,
                    "allergens": { "declared": true, "contains": ["GLUTEN", "SOYBEANS", "MILK"] },
                    "meat": "MEAT_FREE",
                    "problems": []
                  }
                }""".formatted(MARGHERITA_JSON));
    }

    /** There is never "contains": a client could read it as the complete list. */
    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            1301 | 4.50 | []
            1302 | 5.00 | ["GLUTEN", "NUTS"]""")
    void allergensThatAreNotDeclaredComeWithTheKnownOnes(long option, String price, String known) {
        assertThat(mvc.get().uri("/menu/dishes/13?option=" + option)).hasStatusOk().bodyJson().isStrictlyEqualTo("""
                {
                  "dish": %s,
                  "choice": {
                    "optionIds": [%d],
                    "price": %s,
                    "allergens": { "declared": false, "known": %s },
                    "meat": "NOT_DECLARED",
                    "problems": []
                  }
                }""".formatted(PANNA_COTTA_JSON, option, price, known));
    }

    /** The comparison of the other tests treats 8.50 and 8.5 as equal. */
    @Test
    void pricesKeepTwoDecimals() {
        assertThat(mvc.get().uri("/menu/dishes/4?option=402")).bodyText()
                .contains("\"price\":8.50", "\"priceDifference\":2.00", "\"price\":10.50");
        assertThat(mvc.get().uri("/menu")).bodyText().contains("\"priceDifference\":0.00");
    }

    @Test
    void aChoiceThatIsNotAllowedHasOnlyTheProblems() {
        assertThat(mvc.get().uri("/menu/dishes/4?option=999&option=403&option=402"))
                .hasStatusOk().bodyJson().isStrictlyEqualTo("""
                {
                  "dish": %s,
                  "choice": {
                    "optionIds": [402, 403, 999],
                    "price": null,
                    "allergens": null,
                    "meat": null,
                    "problems": [
                      { "type": "OPTION_NOT_OFFERED", "optionIds": [999] },
                      { "type": "OPTIONS_NOT_COMPATIBLE", "optionIds": [402, 403] }
                    ]
                  }
                }""".formatted(MARGHERITA_JSON));
    }

    /** Radio buttons send an empty value when the customer keeps the default. */
    @ParameterizedTest
    @ValueSource(strings = {"", "?option=", "?option=&option="})
    void withoutOptionsThePriceIsTheOneOfTheDish(String query) {
        assertThat(mvc.get().uri("/menu/dishes/4" + query)).hasStatusOk().bodyJson().extractingPath("$.choice")
                .asMap().containsEntry("price", 8.5).containsEntry("optionIds", List.of());
    }

    @Test
    void aDishThatIsNotOnTheMenuIsNotFound() {
        assertThat(mvc.get().uri("/menu/dishes/5")).hasStatus(HttpStatus.NOT_FOUND);
    }

    private static DishOption option(long id, String name, String priceDifference, AllergenInfo addedAllergens) {
        return new DishOption(id, name, new BigDecimal(priceDifference), addedAllergens, MeatContent.MEAT_FREE);
    }
}
