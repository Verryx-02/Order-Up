package com.orderup.menu.adapters;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Each query reads the dishes together with their groups and options, so a longer menu needs no more queries. */
interface DishJpaRepository extends JpaRepository<DishEntity, Long> {

    /** The order of the groups and of the options is in the entities. */
    @Query("""
            select dish from DishEntity dish
            join fetch dish.category category
            left join fetch dish.optionGroups optionGroup
            left join fetch optionGroup.options
            order by category.position, category.id, dish.position, dish.id
            """)
    List<DishEntity> findMenu();

    @Query("""
            select dish from DishEntity dish
            join fetch dish.category
            left join fetch dish.optionGroups optionGroup
            left join fetch optionGroup.options
            where dish.id = :id
            """)
    Optional<DishEntity> findWithOptions(long id);

    List<DishName> findByIdIn(Set<Long> ids);
}
