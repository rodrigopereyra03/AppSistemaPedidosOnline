package com.example.config.kafka;

import com.example.events.UserNotFoundEvent;
import com.example.events.UserValidatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String USER_VALIDATED_TOPIC = "user.validated.v1";
    private static final String USER_NOTFOUND_TOPIC = "user.notfound.v1";
    @Value("${topic.user.created}")
    private String userCreatedTopic;

    public void sendUserValidated(UserValidatedEvent event) {
        log.info("Publishing UserValidatedEvent for order: {}", event.getOrderId());
        kafkaTemplate.send(USER_VALIDATED_TOPIC, String.valueOf(event.getOrderId()), event);
    }

    public void sendUserNotFound(UserNotFoundEvent event) {
        log.info("Publishing UserNotFoundEvent for order: {}", event.getOrderId());
        kafkaTemplate.send(USER_NOTFOUND_TOPIC, String.valueOf(event.getOrderId()), event);
    }

    public void sendUserCreatedEvent(com.example.events.UserCreatedEvent event) {
        kafkaTemplate.send(userCreatedTopic, event);
    }
}


