package com.elroi.payment_services.payment;

import com.elroi.payment_services.payment.dtos.PaymentPageResponse;
import com.elroi.payment_services.payment.dtos.PaymentResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Service
public class PaymentPaginationService {

    private final PaymentRepository repository;

    public PaymentPaginationService(PaymentRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PaymentPageResponse list(String cursor, int limit) {
        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException("Limit must be between 1 and 100");
        }
        Long beforeId = cursor == null || cursor.isBlank() ? null : decodeCursor(cursor);
        Pageable pageable = PageRequest.of(0, limit + 1);
        List<Payment> results = beforeId == null
                ? repository.findAllByOrderByIdDesc(pageable)
                : repository.findAllByIdLessThanOrderByIdDesc(beforeId, pageable);

        boolean hasNext = results.size() > limit;
        List<Payment> page = hasNext ? results.subList(0, limit) : results;
        String nextCursor = hasNext ? encodeCursor(page.getLast().getId()) : null;

        return new PaymentPageResponse(
                page.stream().map(PaymentResponse::from).toList(), nextCursor, hasNext);
    }

    private String encodeCursor(Long id) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(id.toString().getBytes(StandardCharsets.UTF_8));
    }

    private Long decodeCursor(String cursor) {
        try {
            String decoded = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8);
            long id = Long.parseLong(decoded);
            if (id < 1) {
                throw new NumberFormatException("Cursor ID must be positive");
            }
            return id;
        } catch (IllegalArgumentException exception) {
            throw new InvalidCursorException();
        }
    }
}
