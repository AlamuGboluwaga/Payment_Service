package com.elroi.payment_services.payment.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.HttpStatusCodeException;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Component
public class PaystackCircuitBreaker {

    private final int failureThreshold;
    private final long openDurationNanos;
    private State state = State.CLOSED;
    private int failures;
    private long openedAtNanos;
    private boolean probeInFlight;

    public PaystackCircuitBreaker(
            @Value("${paystack.circuit-breaker.failure-threshold:5}") int failureThreshold,
            @Value("${paystack.circuit-breaker.open-duration-ms:30000}") long openDurationMillis) {
        if (failureThreshold < 1 || openDurationMillis < 1) {
            throw new IllegalArgumentException("Circuit-breaker settings must be positive");
        }
        this.failureThreshold = failureThreshold;
        this.openDurationNanos = TimeUnit.MILLISECONDS.toNanos(openDurationMillis);
    }

    public <T> T execute(Supplier<T> operation) {
        boolean probe = acquirePermit();
        try {
            T result = operation.get();
            recordSuccess(probe);
            return result;
        } catch (RuntimeException exception) {
            if (isUpstreamFailure(exception)) {
                recordFailure(probe);
            } else {
                recordSuccess(probe);
            }
            throw exception;
        }
    }

    private synchronized boolean acquirePermit() {
        if (state == State.OPEN) {
            long elapsed = System.nanoTime() - openedAtNanos;
            if (elapsed < openDurationNanos) {
                long retryAfterSeconds = Math.max(
                        1, TimeUnit.NANOSECONDS.toSeconds(openDurationNanos - elapsed) + 1);
                throw new CircuitBreakerOpenException(retryAfterSeconds);
            }
            state = State.HALF_OPEN;
        }
        if (state == State.HALF_OPEN) {
            if (probeInFlight) {
                throw new CircuitBreakerOpenException(1);
            }
            probeInFlight = true;
            return true;
        }
        return false;
    }

    private synchronized void recordSuccess(boolean probe) {
        if (probe && state == State.HALF_OPEN) {
            close();
        } else if (state == State.CLOSED) {
            failures = 0;
        }
    }

    private synchronized void recordFailure(boolean probe) {
        if (probe && state == State.HALF_OPEN) {
            open();
            return;
        }
        if (state == State.CLOSED && ++failures >= failureThreshold) {
            open();
        }
    }

    private boolean isUpstreamFailure(RuntimeException exception) {
        if (exception instanceof ResourceAccessException) {
            return true;
        }
        if (exception instanceof HttpStatusCodeException statusException) {
            return statusException.getStatusCode().is5xxServerError()
                    || statusException instanceof HttpClientErrorException
                    && statusException.getStatusCode().value() == 429;
        }
        return true;
    }

    private void close() {
        state = State.CLOSED;
        failures = 0;
        probeInFlight = false;
    }

    private void open() {
        state = State.OPEN;
        openedAtNanos = System.nanoTime();
        probeInFlight = false;
    }

    private enum State {
        CLOSED,
        OPEN,
        HALF_OPEN
    }

    public static final class CircuitBreakerOpenException extends RuntimeException {
        private final long retryAfterSeconds;

        public CircuitBreakerOpenException(long retryAfterSeconds) {
            super("Paystack is temporarily unavailable");
            this.retryAfterSeconds = retryAfterSeconds;
        }

        public long getRetryAfterSeconds() {
            return retryAfterSeconds;
        }
    }
}
