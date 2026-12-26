package com.orderup.identity.adapters;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data writes the SQL for us, from the name of the method. */
interface UserJpaRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByEmailLookup(String emailLookup); // kh
}