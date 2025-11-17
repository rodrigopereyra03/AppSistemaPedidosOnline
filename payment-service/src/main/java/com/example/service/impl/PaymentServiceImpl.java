package com.example.service.impl;

import com.example.config.kafka.PaymentProducer;
import com.example.domain.models.Payment;
import com.example.events.OrderCreatedEvent;
import com.example.events.PaymentRejectedEvent;
import com.example.events.PaymentReservedEvent;
import com.example.repository.IPaymentRepository;
import com.example.service.IPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements IPaymentService {

    private final IPaymentRepository repository;
    private final PaymentProducer producer;

    @Override
    @Transactional
    public void processOrderPayment(OrderCreatedEvent event) {
        log.info("Processing payment for order: {}, amount: {}", event.getOrderId(), event.getTotalAmount());

        // Check if payment already exists (idempotency)
        Optional<Payment> existingPayment = repository.findByOrderId(event.getOrderId());
        if (existingPayment.isPresent()) {
            log.warn("Payment already exists for order: {}", event.getOrderId());
            return;
        }

        Payment payment = Payment.builder()
                .orderId(event.getOrderId())
                .userId(event.getUserId())
                .amount(event.getTotalAmount())
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .build();

        payment = repository.save(payment);

        boolean paymentSuccessful = processPaymentWithGateway(event.getUserId(), event.getTotalAmount());

        if (paymentSuccessful) {
            payment.setStatus("RESERVED");
            payment.setPaymentId("PAY_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            payment.setUpdatedAt(LocalDateTime.now());
            repository.save(payment);

            PaymentReservedEvent reservedEvent = new PaymentReservedEvent(
                    event.getOrderId(),
                    event.getUserId(),
                    event.getTotalAmount(),
                    payment.getPaymentId(),
                    true,
                    LocalDateTime.now()
            );
            producer.sendPaymentReserved(reservedEvent);
            log.info("Payment reserved for order: {}", event.getOrderId());
        } else {
            payment.setStatus("REJECTED");
            payment.setReason("INSUFFICIENT_FUNDS");
            payment.setUpdatedAt(LocalDateTime.now());
            repository.save(payment);

            PaymentRejectedEvent rejectedEvent = new PaymentRejectedEvent(
                    event.getOrderId(),
                    event.getUserId(),
                    event.getTotalAmount(),
                    "INSUFFICIENT_FUNDS",
                    LocalDateTime.now()
            );
            producer.sendPaymentRejected(rejectedEvent);
            log.warn("Payment rejected for order: {}", event.getOrderId());
        }
    }

    /**
     * In production, this would call a real payment gateway (Stripe, PayPal, etc.)
     */
    private boolean processPaymentWithGateway(Long userId, Double amount) {
        // Simulate: reject payments over 1000 or user ID ending in 9
        if (amount > 10000.0) {
            return false;
        }
        if (userId % 10 == 9) {
            return false; // Simulate some users having insufficient funds
        }
        return true;
    }
}


