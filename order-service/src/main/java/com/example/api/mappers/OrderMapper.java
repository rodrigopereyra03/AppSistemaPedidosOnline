package com.example.api.mappers;

import com.example.api.dto.*;
import com.example.domain.models.Order;
import com.example.domain.models.OrderItem;
import com.example.events.OrderCreatedEvent;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

public class OrderMapper {
    public static Order toEntity(CreateOrderRequest request) {
        Order order = Order.builder()
                .userId(request.getUserId())
                .totalAmount(request.getTotalAmount())
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .build();

        if (request.getItems() != null) {
            order.setItems(request.getItems().stream()
                    .map(item -> OrderItem.builder()
                            .order(order)
                            .productId(item.getProductId())
                            .quantity(item.getQuantity())
                            .price(item.getPrice())
                            .build())
                    .collect(Collectors.toList()));
        }

        return order;
    }

    public static OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .items(order.getItems() != null ? order.getItems().stream()
                        .map(item -> OrderItemResponse.builder()
                                .productId(item.getProductId())
                                .quantity(item.getQuantity())
                                .price(item.getPrice())
                                .build())
                        .collect(Collectors.toList()) : null)
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }

    public static OrderCreatedEvent toEvent(Order order) {
        return new OrderCreatedEvent(
                order.getId(),
                order.getUserId(),
                order.getItems() != null ? order.getItems().stream()
                        .map(item -> new com.example.events.OrderItem(
                                item.getProductId(),
                                item.getQuantity(),
                                item.getPrice()))
                        .collect(Collectors.toList()) : null,
                order.getTotalAmount(),
                order.getCreatedAt()
        );
    }
}
