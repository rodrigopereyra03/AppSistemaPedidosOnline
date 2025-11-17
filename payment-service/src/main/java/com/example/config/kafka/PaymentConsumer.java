package com.example.config.kafka;

import com.example.events.OrderCreatedEvent;
import com.example.service.IPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentConsumer {

    private final IPaymentService paymentService;

    @KafkaListener(topics = "order.created.v1", groupId = "payment-service-group")
    public void consumeOrderCreated(OrderCreatedEvent event) {
        try {
            log.info("Received OrderCreatedEvent for payment processing: {}", event.getOrderId());
            paymentService.processOrderPayment(event);
        } catch (Exception e) {
            log.error("Error processing OrderCreatedEvent in payment service: {}", e.getMessage(), e);
        }
    }
}


