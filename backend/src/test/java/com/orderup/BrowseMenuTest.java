package com.orderup;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

import com.orderup.menu.MenuRows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.json.JsonPathValueAssert;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * What a customer without login can do with the menu: one test for each criterion of the issue. The criterion on the
 * sample menu is in SampleMenuTest. Every test is undone at its end.
 */
@Tag("issue-35")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class BrowseMenuTest {

    @Autowired
    MockMvcTester mvc;

    @Autowired
    JdbcTemplate jdbc;

    private long sorbet;
    private long small;
    private long large;
    private long mint;
    private long soup;
    private long baconCroutons;

    @BeforeEach
    void writeTheMenu() {
        MenuRows rows = new MenuRows(jdbc);
        long desserts = rows.addCategory(2, "Desserts");
        rows.addCategory(3, "Without dishes");
        long starters = rows.addCategory(1, "Starters");
        // The ingredients come from the name, until #40
        sorbet = rows.addDish(desserts, 1, "Lemon sorbet", "3.90", "{}");
        soup = rows.addDish(starters, 1, "Soup", "5.90", "{CELERY}");
        long size = rows.addGroup(sorbet, 1, "Size", 1, "Regular");
        small = rows.addOption(size, 1, "Small", "-1.00", "{}");
        large = rows.addOption(size, 2, "Large", "1.50", "{}");
        mint = rows.addOption(rows.addGroup(sorbet, 2, "Extras", null, null), 1, "Mint", "0.30", "{}");
        baconCroutons = rows.addOption(rows.addGroup(soup, 1, "Extras", null, null), 1, "Bacon croutons", "1.20",
                "{GLUTEN}");
    }

    @Test
    void theCustomerSeesTheDishesByCategoryWithTheirDetails() {
        assertPath("/menu", "$[*].category").isEqualTo(List.of("Starters", "Desserts"));
        assertPath("/menu", "$[*].dishes[*].name").isEqualTo(List.of("Soup", "Lemon sorbet"));
        assertPath("/menu", "$[0].dishes[0].allergens.contains").isEqualTo(List.of("CELERY"));
        assertPath("/menu", "$[1].dishes[0].description").isEqualTo("A test dish");
        assertPath("/menu", "$[1].dishes[0].price").isEqualTo(3.9);
        assertPath("/menu", "$[1].dishes[0].ingredients").isEqualTo(List.of("lemons", "sugar", "water"));
    }

    @Test
    void theCustomerCanChooseOnlyValidOptionsAndSeesThePrice() {
        assertPath(choice(sorbet, large, mint), "$.choice.price").isEqualTo(5.7);
        assertPath(choice(sorbet, small), "$.choice.price").isEqualTo(2.9);

        String twoSizes = choice(sorbet, small, large);
        assertPath(twoSizes, "$.choice.price").isNull();
        assertPath(twoSizes, "$.choice.problems[*].type").isEqualTo(List.of("OPTIONS_NOT_COMPATIBLE"));
    }

    @Test
    void theCustomerSeesTheAllergensAndTheMeatOfTheChoice() {
        assertPath(choice(soup), "$.choice.allergens.contains").isEqualTo(List.of("CELERY"));
        assertPath(choice(soup), "$.choice.meat").isEqualTo("MEAT_FREE");

        assertPath(choice(soup, baconCroutons), "$.choice.allergens.contains").isEqualTo(List.of("GLUTEN", "CELERY"));
        assertPath(choice(soup, baconCroutons), "$.choice.meat").isEqualTo("CONTAINS_MEAT");
    }

    /** The address of the dish with these options. */
    private String choice(long dish, long... optionIds) {
        return "/menu/dishes/" + dish + LongStream.of(optionIds).mapToObj(id -> "option=" + id)
                .collect(Collectors.joining("&", "?", ""));
    }

    private JsonPathValueAssert assertPath(String address, String path) {
        return assertThat(mvc.get().uri(address)).hasStatusOk().bodyJson().extractingPath(path);
    }
}
