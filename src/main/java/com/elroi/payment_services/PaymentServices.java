package com.elroi.payment_services;

import com.elroi.payment_services.payment.GblobalExceptionHandler.DuplicateIdempotencyKey;
import com.elroi.payment_services.payment.GblobalExceptionHandler.InvalidAmountException;
import com.elroi.payment_services.payment.*;
import com.elroi.payment_services.payment.dtos.PaymentRequest;
import com.elroi.payment_services.payment.dtos.PaymentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Slf4j
@Service
public class PaymentServices {

    private final PaymentRepository repository;

    private final PaystackClient paystack;
    private String callbackurl;


    public PaymentServices(PaymentRepository repository, PaystackClient paystack, Environment env) {

        this.repository = repository;
        this.paystack = paystack;
        this.callbackurl = env.getProperty("paystack.callback-url");

    }

    public PaymentResponse initialize(PaymentRequest request, String idempotencyKey) {

        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 100) {
            throw new RuntimeException("Valid Idempotence key is required");
        }

        var transactionExists = repository.findByIdempotencyKey(idempotencyKey);
        if (transactionExists.isPresent()) {
            var transaction = transactionExists.get();

            if (!transaction.getEmail().equalsIgnoreCase(request.getEmail()) || transaction.getAmount().compareTo(request.getAmount()) != 0) {
                throw new DataIntegrityViolationException("message : This Idempotency Key has already been used with another transaction details");
            } else {
                throw new DuplicateIdempotencyKey("message : This transaction already exists");
            }
        }
        try {
            BigDecimal amount = request.getAmount().setScale(2, RoundingMode.UNNECESSARY);
            String reference = "PAY-" + UUID.randomUUID().toString().replace("-", "");
            PaymentStatus status = PaymentStatus.PENDING;
            Payment payment = new Payment(request.getEmail(), amount, reference, idempotencyKey);
//          Payment payment = Payment.builder().email(request.getEmail()).amount(amount).currency("NGN").reference(reference).idempotencyKey(idempotencyKey).status(status).build();
            Payment savedepayment = repository.saveAndFlush(payment);
            Long amountKobo = amount.movePointRight(2).longValueExact();
            var data = paystack.initialize(request.getEmail(), amountKobo, reference, callbackurl);
            savedepayment.setAuthorizationUrl(data.path("authorization_url").asString());
            log.info("JsonNode {}", data);


            return PaymentResponse.from(repository.save(payment));
        } catch (ArithmeticException e) {
            throw new InvalidAmountException("message : Transaction amount must have at most 2 decimal places");
        }

    }


    public PaymentResponse verify(String reference) {

        Payment payment = repository.findByReference(reference).orElseThrow(() -> new PaymentNotFoundException(reference));

        if (payment.getStatus().equals(PaymentStatus.SUCCESS)) {
            PaymentResponse.from(payment);
        }
        var data = paystack.verify(reference);
        log.info("Verified {}", data);

        String verifiedReference = data.path("reference").asString();
        String verifiedStatus = data.path("status").asString();
        Long verifiedAmount = data.path("amount").longValue(-1);
        String verifiedCurrency = data.path("currency").toString();
        var verifiedId = data.path("id");
        if ("success".equalsIgnoreCase(verifiedStatus)) {
            payment.setStatus(PaymentStatus.SUCCESS);
            if (verifiedId.canConvertToLong()) {
                payment.setProviderTransactionId(verifiedId.longValue());
            }
        } else if ("failed".equalsIgnoreCase(verifiedStatus) || "abandoned".equalsIgnoreCase(verifiedStatus)) {
            payment.setStatus(PaymentStatus.FAILED);
        }

        return PaymentResponse.from(payment);
    }

//    @Transactional(readOnly = true)
//    public PaymentResponse get(String reference) {
//        return PaymentResponse.from(repository.findByReference(reference).orElseThrow(() -> new PaymentNotFoundException(reference)));
// }
}
