package com.katyella.demo;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;

/**
 * Lifecycle annotations, expected exceptions, Hamcrest asserts, and an ignored test.
 */
public class InvoiceCalculatorTest {

    private static Map<String, BigDecimal> taxRates;

    private InvoiceCalculator calculator;

    @BeforeClass
    public static void loadTaxTable() {
        taxRates = new HashMap<>();
        taxRates.put("DE", new BigDecimal("0.19"));
        taxRates.put("US-VA", new BigDecimal("0.053"));
    }

    @AfterClass
    public static void clearTaxTable() {
        taxRates = null;
    }

    @Before
    public void setUp() {
        calculator = new InvoiceCalculator();
    }

    @After
    public void tearDown() {
        calculator = null;
    }

    @Test
    public void lineTotalMultipliesUnitPriceByQuantity() {
        BigDecimal total = calculator.lineTotal(new BigDecimal("19.95"), 3);
        assertEquals("line total should be unit price times quantity",
                new BigDecimal("59.85"), total);
    }

    @Test
    public void zeroQuantityProducesZeroLineTotal() {
        BigDecimal total = calculator.lineTotal(new BigDecimal("42.00"), 0);
        assertEquals("zero quantity should produce a zero line total",
                new BigDecimal("0.00"), total);
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeQuantityIsRejected() {
        calculator.lineTotal(new BigDecimal("10.00"), -1);
    }

    @Test
    public void addTaxAppliesTheGermanVatRate() {
        BigDecimal taxed = calculator.addTax(new BigDecimal("100.00"), taxRates.get("DE"));
        assertThat(taxed, is(equalTo(new BigDecimal("119.00"))));
    }

    @Test
    public void addTaxAppliesTheVirginiaSalesTaxRate() {
        BigDecimal taxed = calculator.addTax(new BigDecimal("200.00"), taxRates.get("US-VA"));
        assertThat(taxed, is(equalTo(new BigDecimal("210.60"))));
    }

    @Ignore("Rounding rule for half-cent line items is still under discussion with accounting, see issue #12")
    @Test
    public void halfCentLineItemsRoundUp() {
        BigDecimal total = calculator.lineTotal(new BigDecimal("0.005"), 1);
        assertEquals("half a cent should round up", new BigDecimal("0.01"), total);
    }
}
