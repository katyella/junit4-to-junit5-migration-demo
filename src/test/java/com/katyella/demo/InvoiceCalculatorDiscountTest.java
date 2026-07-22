package com.katyella.demo;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collection;

import static org.junit.Assert.assertEquals;

/**
 * Parameterized runner covering every volume discount tier and both boundaries.
 */
@RunWith(Parameterized.class)
public class InvoiceCalculatorDiscountTest {

    @Parameters(name = "{index}: subtotal {0} discounts to {1}")
    public static Collection<Object[]> discountCases() {
        return Arrays.asList(new Object[][] {
            { "0.00", "0.00" },
            { "100.00", "100.00" },
            { "499.99", "499.99" },
            { "500.00", "475.00" },
            { "999.99", "949.99" },
            { "1000.00", "900.00" },
            { "2500.00", "2250.00" }
        });
    }

    private final BigDecimal subtotal;
    private final BigDecimal expectedTotal;

    public InvoiceCalculatorDiscountTest(String subtotal, String expectedTotal) {
        this.subtotal = new BigDecimal(subtotal);
        this.expectedTotal = new BigDecimal(expectedTotal);
    }

    @Test
    public void appliesTheCorrectDiscountTier() {
        InvoiceCalculator calculator = new InvoiceCalculator();
        assertEquals("discounted subtotal for " + subtotal,
                expectedTotal, calculator.applyVolumeDiscount(subtotal));
    }
}
