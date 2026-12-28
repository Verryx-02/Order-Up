package com.orderup.menu;

import java.util.List;

/** The dishes on the menu. Used by assistant to base its suggestions on the real menu. */
public interface MenuCatalog {

    /** Returns every dish on the menu, also those that cannot be prepared now: availability knows the portions left. */
    List<Dish> findAll();
}
