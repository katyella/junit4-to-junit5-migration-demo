package com.katyella.demo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * MockitoJUnitRunner with @Mock and @InjectMocks, plus a second expected-exception test.
 */
@ExtendWith(MockitoExtension.class)
class PaymentProcessorTest {

    @Mock
    private PaymentGateway gateway;

    @Mock
    private AuditLog auditLog;

    @InjectMocks
    private PaymentProcessor processor;

    @Test
    void approvedChargeReturnsTheGatewayTransactionId() {
        when(gateway.charge("tok-visa-1", new BigDecimal("25.00")))
                .thenReturn(GatewayResponse.approved("tx-42"));

        String transactionId = processor.charge("tok-visa-1", new BigDecimal("25.00"));

        assertEquals("tx-42", transactionId, "transaction id should come straight from the gateway");
        verify(auditLog).record(startsWith("APPROVED"));
    }

    @Test
    void declinedChargeThrowsPaymentDeclinedException() {
        when(gateway.charge("tok-visa-2", new BigDecimal("9000.00")))
                    .thenReturn(GatewayResponse.declined("insufficient funds"));
        assertThrows(PaymentDeclinedException.class, () ->

            processor.charge("tok-visa-2", new BigDecimal("9000.00")));
    }

    @Test
    void declinedChargeIsWrittenToTheAuditLog() {
        when(gateway.charge("tok-visa-3", new BigDecimal("75.00")))
                .thenReturn(GatewayResponse.declined("card expired"));

        try {
            processor.charge("tok-visa-3", new BigDecimal("75.00"));
            fail("expected PaymentDeclinedException");
        } catch (PaymentDeclinedException expected) {
            assertEquals("payment declined: card expired", expected.getMessage(), "exception should carry the gateway reason");
        }
        verify(auditLog).record(startsWith("DECLINED"));
    }

    @Test
    void blankCardTokenNeverReachesTheGateway() {
        try {
            processor.charge("   ", new BigDecimal("10.00"));
            fail("expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            verifyNoInteractions(gateway, auditLog);
        }
    }
}
