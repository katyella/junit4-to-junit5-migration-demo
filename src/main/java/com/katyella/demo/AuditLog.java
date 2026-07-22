package com.katyella.demo;

/**
 * Append-only audit trail for payment activity.
 */
public interface AuditLog {

    void record(String entry);
}
