package com.elroi.payment_services;

import com.elroi.payment_services.payment.config.PaystackCircuitBreaker;
import com.elroi.payment_services.payment.config.PaystackCircuitBreaker.CircuitBreakerOpenException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaystackCircuitBreakerTests {

    @Test
    void opensAfterRepeatedFailuresAndClosesAfterSuccessfulProbe() throws InterruptedException {
        PaystackCircuitBreaker circuitBreaker = new PaystackCircuitBreaker(2, 10);

        assertThrows(IllegalStateException.class,
                () -> circuitBreaker.execute(() -> { throw new IllegalStateException("upstream"); }));
        assertThrows(IllegalStateException.class,
                () -> circuitBreaker.execute(() -> { throw new IllegalStateException("upstream"); }));
        assertThrows(CircuitBreakerOpenException.class, () -> circuitBreaker.execute(() -> "blocked"));

        Thread.sleep(20);
        assertEquals("recovered", circuitBreaker.execute(() -> "recovered"));
        assertEquals("available", circuitBreaker.execute(() -> "available"));
    }
}
