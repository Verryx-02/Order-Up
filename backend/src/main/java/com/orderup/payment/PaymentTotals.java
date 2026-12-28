package com.orderup.payment;

import java.math.BigDecimal;

/**
 * Amounts of a group of orders. Each payment counts in one total only, and cancelled payments in none.
 *
 * @param paid     what customers paid, without what they got back
 * @param refunded what customers paid and got back
 * @param unpaid   what customers still have to pay, uncollected orders included
 */
public record PaymentTotals(BigDecimal paid, BigDecimal refunded, BigDecimal unpaid) {
}
