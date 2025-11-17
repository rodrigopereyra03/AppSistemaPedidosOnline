package com.example.repository;

import com.example.domain.models.Order;

import java.util.Optional;

public interface IOrderRepository {
    boolean existsById(Long id);
    Order save(Order order);
    Optional<Order> findById(Long id);
}
