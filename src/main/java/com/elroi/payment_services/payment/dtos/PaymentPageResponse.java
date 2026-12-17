package com.elroi.payment_services.payment.dtos;

import java.util.List;

public record PaymentPageResponse(
        List<PaymentResponse> payments,
        String nextCursor,
        boolean hasNext) {
}
