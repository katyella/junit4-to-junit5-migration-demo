package com.katyella.demo;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Parameterized runner covering every volume discount tier and both boundaries.
 */
public class InvoiceCalculatorDiscountTest {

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

    private BigDecimal subtotal;
    private BigDecimal expectedTotal;

    public void initInvoiceCalculatorDiscountTest(String subtotal, String expectedTotal) {
        this.subtotal = new BigDecimal(subtotal);
        this.expectedTotal = new BigDecimal(expectedTotal);
    }

    @MethodSource("discountCases")
    @ParameterizedTest(name = "{index}: subtotal {0} discounts to {1}")
    public void appliesTheCorrectDiscountTier(String subtotal,String expectedTotal) {
        initInvoiceCalculatorDiscountTest(subtotal, expectedTotal);
        InvoiceCalculator calculator = new InvoiceCalculator();
        assertEquals(expectedTotal, calculator.applyVolumeDiscount(subtotal), "discounted subtotal for " + subtotal);
    }
}
