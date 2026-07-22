package com.katyella.demo;

import java.math.BigDecimal;

/**
 * External payment provider. Implemented by an HTTP client in a real system,
 * mocked in tests.
 */
public interface PaymentGateway {

    GatewayResponse charge(String cardToken, BigDecimal amount);
}
