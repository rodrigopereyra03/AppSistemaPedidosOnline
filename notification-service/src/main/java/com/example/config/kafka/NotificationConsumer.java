package com.example.config.kafka;

import com.example.events.OrderCancelledEvent;
import com.example.events.OrderConfirmedEvent;
import com.example.service.INotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final INotificationService notificationService;

    @KafkaListener(topics = "order.confirmed.v1", groupId = "notification-service-group")
    public void consumeOrderConfirmed(OrderConfirmedEvent event) {
        try {
            log.info("Received OrderConfirmedEvent: {}", event.getOrderId());
            notificationService.sendOrderConfirmedNotification(event);
        } catch (Exception e) {
            log.error("Error processing OrderConfirmedEvent: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "order.cancelled.v1", groupId = "notification-service-group")
    public void consumeOrderCancelled(OrderCancelledEvent event) {
        try {
            log.info("Received OrderCancelledEvent: {}", event.getOrderId());
            notificationService.sendOrderCancelledNotification(event);
        } catch (Exception e) {
            log.error("Error processing OrderCancelledEvent: {}", e.getMessage(), e);
        }
    }
}


