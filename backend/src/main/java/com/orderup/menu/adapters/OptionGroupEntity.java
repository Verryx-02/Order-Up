package com.orderup.menu.adapters;

import java.util.Set;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/** One row of the table option_groups, with its options. */
@Entity
@Table(name = "option_groups")
class OptionGroupEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private Integer maxChoices; // null: no limit

    private String defaultName;

    private int position;

    @OneToMany
    @JoinColumn(name = "group_id")
    @OrderBy("position, id")
    private Set<DishOptionEntity> options;

    Long getId() {
        return id;
    }

    String getName() {
        return name;
    }

    Integer getMaxChoices() {
        return maxChoices;
    }

    String getDefaultName() {
        return defaultName;
    }

    Set<DishOptionEntity> getOptions() {
        return options;
    }
}
