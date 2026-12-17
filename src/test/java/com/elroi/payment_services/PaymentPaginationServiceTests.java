package com.elroi.payment_services;

import com.elroi.payment_services.payment.InvalidCursorException;
import com.elroi.payment_services.payment.Payment;
import com.elroi.payment_services.payment.PaymentPaginationService;
import com.elroi.payment_services.payment.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PaymentPaginationServiceTests {

    private final PaymentRepository repository = mock(PaymentRepository.class);
    private final PaymentPaginationService service = new PaymentPaginationService(repository);

    @Test
    void returnsNextCursorAndUsesItToFetchTheNextPage() {
        when(repository.findAllByOrderByIdDesc(any(Pageable.class)))
                .thenReturn(List.of(payment(3), payment(2), payment(1)));
        when(repository.findAllByIdLessThanOrderByIdDesc(eq(2L), any(Pageable.class)))
                .thenReturn(List.of(payment(1)));

        var firstPage = service.list(null, 2);
        var secondPage = service.list(firstPage.nextCursor(), 2);

        assertEquals(2, firstPage.payments().size());
        assertTrue(firstPage.hasNext());
        assertEquals("Mg", firstPage.nextCursor());
        assertEquals(List.of("PAY-1"), secondPage.payments().stream()
                .map(payment -> payment.reference()).toList());
        assertEquals(false, secondPage.hasNext());
        verify(repository).findAllByIdLessThanOrderByIdDesc(eq(2L), any(Pageable.class));
    }

    @Test
    void rejectsMalformedCursor() {
        assertThrows(InvalidCursorException.class, () -> service.list("not-a-cursor", 20));
    }

    private Payment payment(long id) {
        Payment payment = new Payment("customer@example.com", BigDecimal.ONE, "PAY-" + id, "key-" + id);
        payment.setId(id);
        return payment;
    }
}
