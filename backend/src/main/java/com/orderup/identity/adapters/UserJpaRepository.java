package com.orderup.identity.adapters;

import java.util.Optional;
import java.util.Set;

import com.orderup.identity.core.Role;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Spring Data writes the SQL for us, from the name of the method or from the query above it. */
interface UserJpaRepository extends JpaRepository<UserEntity, Long> {

    /** Reads only the columns that are in LoginData. */
    Optional<LoginData> findByEmailLookup(String emailLookup); // kh

    @Query("select role from UserEntity user join user.roles role where user.id = :userId")
    Set<Role> findRoles(long userId);
}