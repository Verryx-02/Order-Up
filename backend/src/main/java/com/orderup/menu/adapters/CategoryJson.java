package com.orderup.menu.adapters;

import java.util.List;

/** A category in the answer of /menu. */
record CategoryJson(String category, List<DishJson> dishes) {
}
