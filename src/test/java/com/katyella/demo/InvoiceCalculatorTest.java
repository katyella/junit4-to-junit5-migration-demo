package com.katyella.demo;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Lifecycle annotations, expected exceptions, Hamcrest asserts, and a disabled test.
 */
class InvoiceCalculatorTest {

    private static Map<String, BigDecimal> taxRates;

    private InvoiceCalculator calculator;

    @BeforeAll
    static void loadTaxTable() {
        taxRates = new HashMap<>();
        taxRates.put("DE", new BigDecimal("0.19"));
        taxRates.put("US-VA", new BigDecimal("0.053"));
    }

    @AfterAll
    static void clearTaxTable() {
        taxRates = null;
    }

    @BeforeEach
    void setUp() {
        calculator = new InvoiceCalculator();
    }

    @AfterEach
    void tearDown() {
        calculator = null;
    }

    @Test
    void lineTotalMultipliesUnitPriceByQuantity() {
        BigDecimal total = calculator.lineTotal(new BigDecimal("19.95"), 3);
        assertEquals(new BigDecimal("59.85"), total,
                "line total should be unit price times quantity");
    }

    @Test
    void zeroQuantityProducesZeroLineTotal() {
        BigDecimal total = calculator.lineTotal(new BigDecimal("42.00"), 0);
        assertEquals(new BigDecimal("0.00"), total,
                "zero quantity should produce a zero line total");
    }

    @Test
    void negativeQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.lineTotal(new BigDecimal("10.00"), -1));
    }

    @Test
    void addTaxAppliesTheGermanVatRate() {
        BigDecimal taxed = calculator.addTax(new BigDecimal("100.00"), taxRates.get("DE"));
        assertThat(taxed, is(equalTo(new BigDecimal("119.00"))));
    }

    @Test
    void addTaxAppliesTheVirginiaSalesTaxRate() {
        BigDecimal taxed = calculator.addTax(new BigDecimal("200.00"), taxRates.get("US-VA"));
        assertThat(taxed, is(equalTo(new BigDecimal("210.60"))));
    }

    @Disabled("Rounding rule for half-cent line items is still under discussion with accounting, see issue #12")
    @Test
    void halfCentLineItemsRoundUp() {
        BigDecimal total = calculator.lineTotal(new BigDecimal("0.005"), 1);
        assertEquals(new BigDecimal("0.01"), total, "half a cent should round up");
    }
}
