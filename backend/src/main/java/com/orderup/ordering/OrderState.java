package com.orderup.ordering;

/**
 * The state of an order. The status of its payment is separate and belongs to payment.
 *
 * <p>The permitted changes and who can make them, still to be confirmed by the team:
 *
 * <pre>
 * SUBMITTED   to ACCEPTED    kitchen staff
 *             to REJECTED    kitchen staff, with a reason
 *             to CANCELLED   the customer, or the staff with a reason
 * ACCEPTED    to PREPARING   kitchen staff
 *             to CANCELLED   the customer, or the staff with a reason
 * PREPARING   to READY       kitchen staff
 *             to CANCELLED   only the staff, with a reason
 * READY       to COLLECTED   collection staff, at the handover
 * </pre>
 *
 * <p>COLLECTED, REJECTED and CANCELLED are final.
 */
// Still open in requirements.md: in which state an order ends when nobody collects it
public enum OrderState {
    SUBMITTED, ACCEPTED, PREPARING, READY, COLLECTED, REJECTED, CANCELLED
}
