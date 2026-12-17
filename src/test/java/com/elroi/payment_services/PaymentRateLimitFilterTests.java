package com.elroi.payment_services;

import com.elroi.payment_services.payment.config.PaymentRateLimitFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentRateLimitFilterTests {

    @Test
    void rejectsRequestsOverTheConfiguredPerIpLimit() throws ServletException, IOException {
        PaymentRateLimitFilter filter = new PaymentRateLimitFilter(2, 60_000);
        AtomicInteger passedThrough = new AtomicInteger();

        MockHttpServletResponse firstResponse = request(filter, passedThrough);
        MockHttpServletResponse secondResponse = request(filter, passedThrough);
        MockHttpServletResponse thirdResponse = request(filter, passedThrough);

        assertEquals(2, passedThrough.get());
        assertEquals(200, firstResponse.getStatus());
        assertEquals(200, secondResponse.getStatus());
        assertEquals(429, thirdResponse.getStatus());
        assertEquals("0", thirdResponse.getHeader("X-RateLimit-Remaining"));
        assertEquals("application/json", thirdResponse.getContentType());
        assertEquals(
                "{\"status\":429,\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded\"}",
                thirdResponse.getContentAsString());
    }

    private MockHttpServletResponse request(
            PaymentRateLimitFilter filter,
            AtomicInteger passedThrough) throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/payments");
        request.setServletPath("/api/payments");
        request.setRemoteAddr("192.0.2.10");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (servletRequest, servletResponse) -> passedThrough.incrementAndGet();
        filter.doFilter(request, response, chain);
        return response;
    }
}
