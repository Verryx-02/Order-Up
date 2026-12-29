package com.orderup.ordering;

/**
 * The state of an order. The status of its payment is separate and belongs to payment.
 *
 * <p>The permitted changes and who can make them:
 *
 * <pre>
 * SUBMITTED   to ACCEPTED        kitchen staff
 *             to REJECTED        kitchen staff, with a reason
 *             to CANCELLED       the customer, or the staff with a reason
 * ACCEPTED    to PREPARING       kitchen staff
 *             to CANCELLED       the customer, or the staff with a reason
 * PREPARING   to READY           kitchen staff
 *             to CANCELLED       only the staff, with a reason
 * READY       to COLLECTED       collection staff, at the handover
 *             to NOT_COLLECTED   collection staff, with a reason
 * </pre>
 *
 * <p>COLLECTED, NOT_COLLECTED, REJECTED and CANCELLED are final.
 *
 * <p>NOT_COLLECTED means that the customer never came. Its payment does not change, and the food does not return to the
 * stock. It is not CANCELLED, because the manager must be able to tell the two cases apart.
 */
public enum OrderState {
    SUBMITTED, ACCEPTED, PREPARING, READY, COLLECTED, NOT_COLLECTED, REJECTED, CANCELLED
}
