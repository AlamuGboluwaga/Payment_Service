package com.elroi.payment_services.payment.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class PaymentRateLimitFilter extends OncePerRequestFilter {

    private final int requestLimit;
    private final long windowMillis;
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();
    private final AtomicInteger requestsSinceCleanup = new AtomicInteger();

    public PaymentRateLimitFilter(
            @Value("${payment.rate-limit.requests:60}") int requestLimit,
            @Value("${payment.rate-limit.window-ms:60000}") long windowMillis) {
        if (requestLimit < 1 || windowMillis < 1) {
            throw new IllegalArgumentException("Rate-limit settings must be positive");
        }
        this.requestLimit = requestLimit;
        this.windowMillis = windowMillis;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return !path.equals("/api/payments") && !path.startsWith("/api/payments/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        long now = System.currentTimeMillis();
        AtomicInteger requestCount = new AtomicInteger();
        Window window = windows.compute(request.getRemoteAddr(), (key, current) -> {
            if (current == null || now - current.startedAt >= windowMillis) {
                current = new Window(now);
            }
            requestCount.set(current.requests.incrementAndGet());
            return current;
        });

        if (requestsSinceCleanup.incrementAndGet() >= 128) {
            requestsSinceCleanup.set(0);
            windows.entrySet().removeIf(entry -> now - entry.getValue().startedAt >= windowMillis);
        }

        long retryAfterSeconds = Math.max(1, (window.startedAt + windowMillis - now + 999) / 1000);
        response.setHeader("X-RateLimit-Limit", Integer.toString(requestLimit));
        response.setHeader(
                "X-RateLimit-Remaining",
                Integer.toString(Math.max(0, requestLimit - requestCount.get())));
        response.setHeader(
                "X-RateLimit-Reset", Long.toString((window.startedAt + windowMillis + 999) / 1000));

        if (requestCount.get() > requestLimit) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", Long.toString(retryAfterSeconds));
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"status\":429,\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private static final class Window {
        private final long startedAt;
        private final AtomicInteger requests = new AtomicInteger();

        private Window(long startedAt) {
            this.startedAt = startedAt;
        }
    }

}
