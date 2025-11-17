package com.example.domain.events;

import com.example.events.OrderCreatedEvent;
import com.example.events.UserCreatedEvent;
import com.example.service.impl.UserValidationServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventConsumer {

    private final UserValidationServiceImpl userValidationService;

    @KafkaListener(topics = "${topic.user.created}", groupId = "user-group")
    public void consume(UserCreatedEvent event) {
        log.info("User created event received: {}", event);
    }

    @KafkaListener(
            topics = "order.created.v1",
            groupId = "user-service-group"
    )
    public void consumeOrderCreated(OrderCreatedEvent event) {
        try {
            log.info("Received OrderCreatedEvent in UserService for order {}", event.getOrderId());
            userValidationService.validateUserForOrder(event);
        } catch (Exception e) {
            log.error("Error processing OrderCreatedEvent: {}", e.getMessage(), e);
        }
    }
}
