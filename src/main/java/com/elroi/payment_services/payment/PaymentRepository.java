package com.elroi.payment_services.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByReference(String reference);
    Optional<Payment> findByIdempotencyKey(String idempotencyKey);
    List<Payment> findAllByOrderByIdDesc(Pageable pageable);
    List<Payment> findAllByIdLessThanOrderByIdDesc(Long id, Pageable pageable);
}
