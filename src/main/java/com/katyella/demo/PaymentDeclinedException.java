package com.katyella.demo;

/**
 * Thrown when the gateway declines a charge.
 */
public class PaymentDeclinedException extends RuntimeException {

    public PaymentDeclinedException(String message) {
        super(message);
    }
}
