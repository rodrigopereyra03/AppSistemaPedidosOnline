package com.example.config.kafka;

import com.example.events.InventoryReservedEvent;
import com.example.events.InventoryRejectedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String INVENTORY_RESERVED_TOPIC = "inventory.reserved.v1";
    private static final String INVENTORY_REJECTED_TOPIC = "inventory.rejected.v1";

    public void sendInventoryReserved(InventoryReservedEvent event) {
        log.info("Publishing InventoryReservedEvent for order: {}, product: {}", 
                event.getOrderId(), event.getProductId());
        kafkaTemplate.send(INVENTORY_RESERVED_TOPIC, String.valueOf(event.getOrderId()), event);
    }

    public void sendInventoryRejected(InventoryRejectedEvent event) {
        log.info("Publishing InventoryRejectedEvent for order: {}, product: {}", 
                event.getOrderId(), event.getProductId());
        kafkaTemplate.send(INVENTORY_REJECTED_TOPIC, String.valueOf(event.getOrderId()), event);
    }
}


