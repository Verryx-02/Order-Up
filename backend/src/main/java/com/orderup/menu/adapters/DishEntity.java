package com.orderup.menu.adapters;

import java.math.BigDecimal;
import java.util.Set;

import com.orderup.menu.Allergen;
import com.orderup.menu.MeatContent;
import com.orderup.menu.ServingTemperature;
import com.orderup.menu.Spiciness;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/** One row of the table dishes, with its category and its option groups. */
@Entity
@Table(name = "dishes")
class DishEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private CategoryEntity category;

    private String name;

    private String description;

    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private Set<Allergen> allergens; // null: not declared. Empty: there are none

    @Enumerated(EnumType.STRING)
    private MeatContent meat;

    @Enumerated(EnumType.STRING)
    private Spiciness spiciness;

    @Enumerated(EnumType.STRING)
    private ServingTemperature servingTemperature;

    private int position;

    // A set and not a list, because Hibernate cannot read two lists with one query. @OrderBy keeps the order
    @OneToMany
    @JoinColumn(name = "dish_id")
    @OrderBy("position, id")
    private Set<OptionGroupEntity> optionGroups;

    Long getId() {
        return id;
    }

    CategoryEntity getCategory() {
        return category;
    }

    String getName() {
        return name;
    }

    String getDescription() {
        return description;
    }

    BigDecimal getPrice() {
        return price;
    }

    Set<Allergen> getAllergens() {
        return allergens;
    }

    MeatContent getMeat() {
        return meat;
    }

    Spiciness getSpiciness() {
        return spiciness;
    }

    ServingTemperature getServingTemperature() {
        return servingTemperature;
    }

    Set<OptionGroupEntity> getOptionGroups() {
        return optionGroups;
    }
}
