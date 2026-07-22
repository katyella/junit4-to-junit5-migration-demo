package com.katyella.demo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pure invoice math: line totals, tiered volume discounts, and tax.
 * All amounts are returned with a scale of two decimal places.
 */
public class InvoiceCalculator {

    private static final BigDecimal SMALL_ORDER_THRESHOLD = new BigDecimal("500.00");
    private static final BigDecimal LARGE_ORDER_THRESHOLD = new BigDecimal("1000.00");
    private static final BigDecimal SMALL_ORDER_DISCOUNT_RATE = new BigDecimal("0.05");
    private static final BigDecimal LARGE_ORDER_DISCOUNT_RATE = new BigDecimal("0.10");

    public BigDecimal lineTotal(BigDecimal unitPrice, int quantity) {
        if (unitPrice == null || unitPrice.signum() < 0) {
            throw new IllegalArgumentException("unit price must be zero or positive");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("quantity must be zero or positive");
        }
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Orders of 500.00 or more get 5 percent off, orders of 1000.00 or more get 10 percent off.
     */
    public BigDecimal applyVolumeDiscount(BigDecimal subtotal) {
        if (subtotal == null || subtotal.signum() < 0) {
            throw new IllegalArgumentException("subtotal must be zero or positive");
        }
        BigDecimal discountRate = BigDecimal.ZERO;
        if (subtotal.compareTo(LARGE_ORDER_THRESHOLD) >= 0) {
            discountRate = LARGE_ORDER_DISCOUNT_RATE;
        } else if (subtotal.compareTo(SMALL_ORDER_THRESHOLD) >= 0) {
            discountRate = SMALL_ORDER_DISCOUNT_RATE;
        }
        BigDecimal discount = subtotal.multiply(discountRate);
        return subtotal.subtract(discount).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal addTax(BigDecimal amount, BigDecimal taxRate) {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("amount must be zero or positive");
        }
        if (taxRate == null || taxRate.signum() < 0) {
            throw new IllegalArgumentException("tax rate must be zero or positive");
        }
        BigDecimal tax = amount.multiply(taxRate);
        return amount.add(tax).setScale(2, RoundingMode.HALF_UP);
    }
}
