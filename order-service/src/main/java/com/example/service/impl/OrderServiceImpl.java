package com.example.service.impl;

import com.example.api.dto.CreateOrderRequest;
import com.example.api.dto.OrderResponse;
import com.example.api.mappers.OrderMapper;
import com.example.domain.models.Order;
import com.example.events.OrderCreatedEvent;
import com.example.repository.IOrderRepository;
import com.example.service.IOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements IOrderService {

    private final IOrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String ORDER_CREATED_TOPIC = "order.created.v1";

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {

        if (request.getTotalAmount() == null || request.getTotalAmount() <= 0) {
            throw new RuntimeException("Invalid amount"); // TODO: custom exception
        }
        
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new RuntimeException("Order must have at least one item");
        }

        Order order = OrderMapper.toEntity(request);
        order = orderRepository.save(order);

        OrderCreatedEvent event = OrderMapper.toEvent(order);
        kafkaTemplate.send(ORDER_CREATED_TOPIC, String.valueOf(order.getId()), event);

        return OrderMapper.toResponse(order);
    }
}
