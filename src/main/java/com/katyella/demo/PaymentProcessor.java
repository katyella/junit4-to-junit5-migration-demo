package com.katyella.demo;

import java.math.BigDecimal;

/**
 * Validates a charge request, forwards it to the gateway, and records the
 * outcome in the audit log.
 */
public class PaymentProcessor {

    private final PaymentGateway gateway;
    private final AuditLog auditLog;

    public PaymentProcessor(PaymentGateway gateway, AuditLog auditLog) {
        this.gateway = gateway;
        this.auditLog = auditLog;
    }

    /**
     * Charges the card and returns the gateway transaction id.
     *
     * @throws IllegalArgumentException for invalid input, before the gateway is contacted
     * @throws PaymentDeclinedException when the gateway declines the charge
     */
    public String charge(String cardToken, BigDecimal amount) {
        if (cardToken == null || cardToken.isBlank()) {
            throw new IllegalArgumentException("card token must not be blank");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        GatewayResponse response = gateway.charge(cardToken, amount);
        if (!response.isApproved()) {
            auditLog.record("DECLINED token=" + cardToken + " amount=" + amount + " reason=" + response.getReason());
            throw new PaymentDeclinedException("payment declined: " + response.getReason());
        }
        auditLog.record("APPROVED token=" + cardToken + " amount=" + amount + " tx=" + response.getTransactionId());
        return response.getTransactionId();
    }
}
