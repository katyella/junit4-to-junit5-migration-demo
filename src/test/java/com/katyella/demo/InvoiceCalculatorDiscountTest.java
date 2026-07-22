package com.katyella.demo;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Parameterized test covering every volume discount tier and both boundaries.
 */
class InvoiceCalculatorDiscountTest {

    @ParameterizedTest(name = "{index}: subtotal {0} discounts to {1}")
    @CsvSource({
        "0.00, 0.00",
        "100.00, 100.00",
        "499.99, 499.99",
        "500.00, 475.00",
        "999.99, 949.99",
        "1000.00, 900.00",
        "2500.00, 2250.00"
    })
    void appliesTheCorrectDiscountTier(String subtotal, String expectedTotal) {
        InvoiceCalculator calculator = new InvoiceCalculator();
        assertEquals(new BigDecimal(expectedTotal),
                calculator.applyVolumeDiscount(new BigDecimal(subtotal)),
                "discounted subtotal for " + subtotal);
    }
}
