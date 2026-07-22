package com.katyella.demo;

/**
 * Outcome of a gateway charge attempt.
 */
public final class GatewayResponse {

    private final boolean approved;
    private final String transactionId;
    private final String reason;

    private GatewayResponse(boolean approved, String transactionId, String reason) {
        this.approved = approved;
        this.transactionId = transactionId;
        this.reason = reason;
    }

    public static GatewayResponse approved(String transactionId) {
        return new GatewayResponse(true, transactionId, null);
    }

    public static GatewayResponse declined(String reason) {
        return new GatewayResponse(false, null, reason);
    }

    public boolean isApproved() {
        return approved;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getReason() {
        return reason;
    }
}
