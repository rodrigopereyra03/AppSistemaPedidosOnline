package com.example.service.impl;

import com.example.config.kafka.InventoryProducer;
import com.example.domain.models.Product;
import com.example.events.InventoryRejectedEvent;
import com.example.events.InventoryReservedEvent;
import com.example.events.OrderCreatedEvent;
import com.example.events.OrderItem;
import com.example.repository.IProductRepository;
import com.example.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final IProductRepository repository;
    private final InventoryProducer producer;

    @Override
    @Transactional
    public void processOrder(OrderCreatedEvent event) {
        log.info("Processing order {} with {} items", event.getOrderId(), 
                event.getItems() != null ? event.getItems().size() : 0);

        if (event.getItems() == null || event.getItems().isEmpty()) {
            log.warn("Order {} has no items", event.getOrderId());
            return;
        }

        for (OrderItem item : event.getItems()) {
            processOrderItem(event.getOrderId(), item);
        }
    }

    private void processOrderItem(Long orderId, OrderItem item) {
        Product product = repository.findById(item.getProductId())
                .orElse(null);

        if (product == null) {
            log.warn("Product {} not found for order {}", item.getProductId(), orderId);
            InventoryRejectedEvent rejectedEvent = new InventoryRejectedEvent(
                    orderId,
                    item.getProductId(),
                    item.getQuantity(),
                    "PRODUCT_NOT_FOUND",
                    null,
                    LocalDateTime.now()
            );
            producer.sendInventoryRejected(rejectedEvent);
            return;
        }

        boolean available = product.getStock() >= item.getQuantity();

        if (available) {
            // Reserve stock
            product.setStock(product.getStock() - item.getQuantity());
            repository.save(product);

            InventoryReservedEvent reservedEvent = new InventoryReservedEvent(
                    orderId,
                    item.getProductId(),
                    item.getQuantity(),
                    true,
                    LocalDateTime.now()
            );
            producer.sendInventoryReserved(reservedEvent);
            log.info("Reserved {} units of product {} for order {}", 
                    item.getQuantity(), item.getProductId(), orderId);
        } else {
            // Reject - insufficient stock
            InventoryRejectedEvent rejectedEvent = new InventoryRejectedEvent(
                    orderId,
                    item.getProductId(),
                    item.getQuantity(),
                    "INSUFFICIENT_STOCK",
                    product.getStock(),
                    LocalDateTime.now()
            );
            producer.sendInventoryRejected(rejectedEvent);
            log.warn("Insufficient stock for product {} in order {}. Available: {}, Requested: {}", 
                    item.getProductId(), orderId, product.getStock(), item.getQuantity());
        }
    }
}