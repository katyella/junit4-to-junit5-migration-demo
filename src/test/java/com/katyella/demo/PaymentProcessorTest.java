package com.katyella.demo;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * MockitoJUnitRunner with @Mock and @InjectMocks, plus a second expected-exception test.
 */
@RunWith(MockitoJUnitRunner.class)
public class PaymentProcessorTest {

    @Mock
    private PaymentGateway gateway;

    @Mock
    private AuditLog auditLog;

    @InjectMocks
    private PaymentProcessor processor;

    @Test
    public void approvedChargeReturnsTheGatewayTransactionId() {
        when(gateway.charge("tok-visa-1", new BigDecimal("25.00")))
                .thenReturn(GatewayResponse.approved("tx-42"));

        String transactionId = processor.charge("tok-visa-1", new BigDecimal("25.00"));

        assertEquals("transaction id should come straight from the gateway",
                "tx-42", transactionId);
        verify(auditLog).record(startsWith("APPROVED"));
    }

    @Test(expected = PaymentDeclinedException.class)
    public void declinedChargeThrowsPaymentDeclinedException() {
        when(gateway.charge("tok-visa-2", new BigDecimal("9000.00")))
                .thenReturn(GatewayResponse.declined("insufficient funds"));

        processor.charge("tok-visa-2", new BigDecimal("9000.00"));
    }

    @Test
    public void declinedChargeIsWrittenToTheAuditLog() {
        when(gateway.charge("tok-visa-3", new BigDecimal("75.00")))
                .thenReturn(GatewayResponse.declined("card expired"));

        try {
            processor.charge("tok-visa-3", new BigDecimal("75.00"));
            fail("expected PaymentDeclinedException");
        } catch (PaymentDeclinedException expected) {
            assertEquals("exception should carry the gateway reason",
                    "payment declined: card expired", expected.getMessage());
        }
        verify(auditLog).record(startsWith("DECLINED"));
    }

    @Test
    public void blankCardTokenNeverReachesTheGateway() {
        try {
            processor.charge("   ", new BigDecimal("10.00"));
            fail("expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            verifyNoInteractions(gateway, auditLog);
        }
    }
}
