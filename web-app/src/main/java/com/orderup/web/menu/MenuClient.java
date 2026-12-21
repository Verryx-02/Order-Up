package com.orderup.web.menu;

import java.util.List;

/** Gets the dishes of the menu. FakeMenuClient is a temporary version. A client that calls the backend will replace it. */
public interface MenuClient {

    List<Dish> getDishes();
}