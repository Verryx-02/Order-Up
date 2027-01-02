package com.orderup.menu.adapters;

import com.orderup.menu.DishChoiceChecker;
import com.orderup.menu.core.DishRepository;
import com.orderup.menu.core.MenuChoiceChecker;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Creates the classes of the core, which do not know Spring. */
@Configuration
class MenuConfiguration {

    @Bean
    DishChoiceChecker dishChoiceChecker(DishRepository dishes) {
        return new MenuChoiceChecker(dishes);
    }
}
