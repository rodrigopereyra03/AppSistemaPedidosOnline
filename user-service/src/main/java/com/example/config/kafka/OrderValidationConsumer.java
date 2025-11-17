package com.example.config.kafka;

import com.example.events.OrderCreatedEvent;
import com.example.service.IUserValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderValidationConsumer {

    private final IUserValidationService userValidationService;

    @KafkaListener(topics = "order.created.v1", groupId = "user-service-group")
    public void consumeOrderCreated(OrderCreatedEvent event) {
        try {
            log.info("Received OrderCreatedEvent for user validation: {}", event.getOrderId());
            userValidationService.validateUserForOrder(event);
        } catch (Exception e) {
            log.error("Error processing OrderCreatedEvent in user service: {}", e.getMessage(), e);
            // In production, send to DLQ
        }
    }
}


