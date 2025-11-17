package com.example.config.kafka;

import com.example.events.OrderCreatedEvent;
import com.example.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryConsumer {

    private final InventoryService service;

    @KafkaListener(topics = "order.created.v1", groupId = "inventory-service-group")
    public void consumeOrderCreated(OrderCreatedEvent event) {
        try {
            log.info("Received OrderCreatedEvent for order: {}", event.getOrderId());
            service.processOrder(event);
        } catch (Exception e) {
            log.error("Error processing OrderCreatedEvent: {}", e.getMessage(), e);
        }
    }
}
