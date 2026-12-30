package com.training.paymentservice.service;
import com.training.paymentservice.entity.Payment;
import com.training.paymentservice.entity.PaymentStatus;
import com.training.paymentservice.repository.PaymentRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j

public class PaymentProcessor {

    private final PaymentRepository paymentRepository;

    public void processPayment(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId).orElseThrow(() ->
                new EntityNotFoundException("Платеж не найден  with id:" + paymentId));
        log.info("Начата обработка платежа id: {}", paymentId);

        if (payment.getStatus() != PaymentStatus.PENDING) {
            log.warn("Платеж id: {} уже обработан, текущий статус: {}", paymentId, payment.getStatus());

            return;
        }
        if (payment.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            payment.setStatus(PaymentStatus.COMPLETED);
            log.info("Платеж id: {} успешно завершен", paymentId);

        } else {
            payment.setStatus(PaymentStatus.FAILED);
            log.warn("Платеж id: {} завершен со статусом FAILED", paymentId);
        }
        paymentRepository.save(payment);

    }

}