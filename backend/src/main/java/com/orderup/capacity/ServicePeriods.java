package com.orderup.capacity;

import java.util.Optional;

/** When the restaurant serves. Used by reporting to know which orders belong to a service period. */
public interface ServicePeriods {

    /** Empty if the period does not exist: the ID comes from the manager's request, so it can be wrong. */
    Optional<ServicePeriod> findById(long id);
}
