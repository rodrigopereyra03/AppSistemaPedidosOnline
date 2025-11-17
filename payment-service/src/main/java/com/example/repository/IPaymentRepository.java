package com.example.repository;

import com.example.domain.models.Payment;

import java.util.Optional;

public interface IPaymentRepository {
    Payment save(Payment payment);
    Optional<Payment> findByOrderId(Long orderId);
}


