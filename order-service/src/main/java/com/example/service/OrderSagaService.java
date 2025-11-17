package com.example.service;

import com.example.domain.models.Order;
import com.example.events.*;
import com.example.repository.IOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderSagaService {

    private final IOrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final IdempotencyService idempotencyService;

    private final Map<Long, OrderSagaState> sagaStates = new ConcurrentHashMap<>();

    private static final String ORDER_CONFIRMED_TOPIC = "order.confirmed.v1";
    private static final String ORDER_CANCELLED_TOPIC = "order.cancelled.v1";

    public void handleInventoryReserved(InventoryReservedEvent event) {
        String eventKey = idempotencyService.generateEventKey(event.getOrderId(), "inventory.reserved");
        if (idempotencyService.isProcessed(eventKey)) {
            log.warn("InventoryReservedEvent already processed for order: {}", event.getOrderId());
            return;
        }
        
        log.info("Received InventoryReservedEvent for order: {}", event.getOrderId());
        updateSagaState(event.getOrderId(), "inventory", true, null);
        idempotencyService.markAsProcessed(eventKey);
        checkAndFinalizeOrder(event.getOrderId());
    }

    public void handleInventoryRejected(InventoryRejectedEvent event) {
        log.info("Received InventoryRejectedEvent for order: {}", event.getOrderId());
        updateSagaState(event.getOrderId(), "inventory", false, event.getReason());
        cancelOrder(event.getOrderId(), "INVENTORY_REJECTED: " + event.getReason());
    }

    public void handlePaymentReserved(PaymentReservedEvent event) {
        log.info("Received PaymentReservedEvent for order: {}", event.getOrderId());
        updateSagaState(event.getOrderId(), "payment", true, null);
        checkAndFinalizeOrder(event.getOrderId());
    }

    public void handlePaymentRejected(PaymentRejectedEvent event) {
        log.info("Received PaymentRejectedEvent for order: {}", event.getOrderId());
        updateSagaState(event.getOrderId(), "payment", false, event.getReason());
        cancelOrder(event.getOrderId(), "PAYMENT_REJECTED: " + event.getReason());
    }

    public void handleUserValidated(UserValidatedEvent event) {
        log.info("Received UserValidatedEvent for order: {}", event.getOrderId());
        updateSagaState(event.getOrderId(), "user", true, null);
        checkAndFinalizeOrder(event.getOrderId());
    }

    public void handleUserNotFound(UserNotFoundEvent event) {
        log.info("Received UserNotFoundEvent for order: {}", event.getOrderId());
        updateSagaState(event.getOrderId(), "user", false, event.getReason());
        cancelOrder(event.getOrderId(), "USER_NOT_FOUND: " + event.getReason());
    }

    private void updateSagaState(Long orderId, String service, boolean success, String reason) {
        sagaStates.computeIfAbsent(orderId, k -> new OrderSagaState()).update(service, success, reason);
    }

    private void checkAndFinalizeOrder(Long orderId) {
        OrderSagaState state = sagaStates.get(orderId);
        if (state == null) {
            return;
        }

        if (state.isAllValidated()) {
            confirmOrder(orderId);
        }
    }

    @Transactional
    protected void confirmOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        if (!"PENDING".equals(order.getStatus())) {
            log.warn("Order {} is not in PENDING status, current: {}", orderId, order.getStatus());
            return;
        }

        order.setStatus("CONFIRMED");
        orderRepository.save(order);

        OrderConfirmedEvent event = new OrderConfirmedEvent(
                orderId,
                order.getUserId(),
                "CONFIRMED",
                LocalDateTime.now()
        );

        kafkaTemplate.send(ORDER_CONFIRMED_TOPIC, String.valueOf(orderId), event);
        log.info("Order {} confirmed", orderId);

        sagaStates.remove(orderId);
    }

    @Transactional
    protected void cancelOrder(Long orderId, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        if (!"PENDING".equals(order.getStatus()) && !"PROCESSING".equals(order.getStatus())) {
            log.warn("Order {} cannot be cancelled, current status: {}", orderId, order.getStatus());
            return;
        }

        order.setStatus("CANCELLED");
        orderRepository.save(order);

        OrderCancelledEvent event = new OrderCancelledEvent(
                orderId,
                order.getUserId(),
                reason,
                LocalDateTime.now()
        );

        kafkaTemplate.send(ORDER_CANCELLED_TOPIC, String.valueOf(orderId), event);
        log.info("Order {} cancelled: {}", orderId, reason);

        sagaStates.remove(orderId);
    }

    private static class OrderSagaState {
        private boolean inventoryValidated = false;
        private boolean paymentValidated = false;
        private boolean userValidated = false;
        private String failureReason = null;

        public void update(String service, boolean success, String reason) {
            switch (service) {
                case "inventory" -> inventoryValidated = success;
                case "payment" -> paymentValidated = success;
                case "user" -> userValidated = success;
            }
            if (!success && reason != null) {
                failureReason = reason;
            }
        }

        public boolean isAllValidated() {
            return inventoryValidated && paymentValidated && userValidated;
        }
    }
}

