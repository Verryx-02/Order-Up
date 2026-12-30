package com.orderup.menu.adapters;

import java.math.BigDecimal;
import java.util.Set;

import com.orderup.menu.Allergen;
import com.orderup.menu.MeatContent;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** One row of the table dish_options. */
@Entity
@Table(name = "dish_options")
class DishOptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private BigDecimal priceDifference;

    @Enumerated(EnumType.STRING)
    private Set<Allergen> addedAllergens; // null: not declared. Empty: it adds none

    @Enumerated(EnumType.STRING)
    private MeatContent addedMeat;

    private int position;

    Long getId() {
        return id;
    }

    String getName() {
        return name;
    }

    BigDecimal getPriceDifference() {
        return priceDifference;
    }

    Set<Allergen> getAddedAllergens() {
        return addedAllergens;
    }

    MeatContent getAddedMeat() {
        return addedMeat;
    }
}
