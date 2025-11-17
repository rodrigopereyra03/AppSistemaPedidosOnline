package com.example.config.kafka;

import com.example.events.*;
import com.example.service.OrderSagaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final OrderSagaService sagaService;

    @KafkaListener(
        topics = "inventory.reserved.v1", 
        groupId = "order-service-group",
        containerFactory = "kafkaListenerContainerFactoryWithRetry"
    )
    public void consumeInventoryReserved(InventoryReservedEvent event) {
        try {
            sagaService.handleInventoryReserved(event);
        } catch (Exception e) {
            log.error("Error processing InventoryReservedEvent after retries: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "inventory.rejected.v1", groupId = "order-service-group")
    public void consumeInventoryRejected(InventoryRejectedEvent event) {
        try {
            sagaService.handleInventoryRejected(event);
        } catch (Exception e) {
            log.error("Error processing InventoryRejectedEvent: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "payment.reserved.v1", groupId = "order-service-group")
    public void consumePaymentReserved(PaymentReservedEvent event) {
        try {
            sagaService.handlePaymentReserved(event);
        } catch (Exception e) {
            log.error("Error processing PaymentReservedEvent: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "payment.rejected.v1", groupId = "order-service-group")
    public void consumePaymentRejected(PaymentRejectedEvent event) {
        try {
            sagaService.handlePaymentRejected(event);
        } catch (Exception e) {
            log.error("Error processing PaymentRejectedEvent: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "user.validated.v1", groupId = "order-service-group")
    public void consumeUserValidated(UserValidatedEvent event) {
        try {
            sagaService.handleUserValidated(event);
        } catch (Exception e) {
            log.error("Error processing UserValidatedEvent: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "user.notfound.v1", groupId = "order-service-group")
    public void consumeUserNotFound(UserNotFoundEvent event) {
        try {
            sagaService.handleUserNotFound(event);
        } catch (Exception e) {
            log.error("Error processing UserNotFoundEvent: {}", e.getMessage(), e);
        }
    }
}

