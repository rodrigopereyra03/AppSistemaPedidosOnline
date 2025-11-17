package com.example.repository.sql;

import com.example.domain.models.Order;
import com.example.repository.IOrderRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class OrderSQLRepository implements IOrderRepository {
    private final IOrderSQLRepository orderSQLRepository;

    public OrderSQLRepository(IOrderSQLRepository orderSQLRepository) {
        this.orderSQLRepository = orderSQLRepository;
    }

    @Override
    public boolean existsById(Long id) {
        return orderSQLRepository.existsById(id);
    }

    @Override
    public Order save(Order order) {
        return orderSQLRepository.save(order);
    }
    @Override
    public Optional<Order> findById(Long id) {
        return orderSQLRepository.findById(id);
    }
}
