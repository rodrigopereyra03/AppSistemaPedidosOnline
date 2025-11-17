package com.example.config.kafka;

import com.example.events.PaymentRejectedEvent;
import com.example.events.PaymentReservedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String PAYMENT_RESERVED_TOPIC = "payment.reserved.v1";
    private static final String PAYMENT_REJECTED_TOPIC = "payment.rejected.v1";

    public void sendPaymentReserved(PaymentReservedEvent event) {
        log.info("Publishing PaymentReservedEvent for order: {}", event.getOrderId());
        kafkaTemplate.send(PAYMENT_RESERVED_TOPIC, String.valueOf(event.getOrderId()), event);
    }

    public void sendPaymentRejected(PaymentRejectedEvent event) {
        log.info("Publishing PaymentRejectedEvent for order: {}", event.getOrderId());
        kafkaTemplate.send(PAYMENT_REJECTED_TOPIC, String.valueOf(event.getOrderId()), event);
    }
}


