package com.example.service.impl;

import com.example.config.kafka.UserEventProducer;
import com.example.domain.models.User;
import com.example.events.OrderCreatedEvent;
import com.example.events.UserNotFoundEvent;
import com.example.events.UserValidatedEvent;
import com.example.repository.IUserRepository;
import com.example.service.IUserValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserValidationServiceImpl implements IUserValidationService {

    private final IUserRepository userRepository;
    private final UserEventProducer userEventProducer;

    @Override
    public void validateUserForOrder(OrderCreatedEvent event) {
        log.info("Validating user {} for order {}", event.getUserId(), event.getOrderId());

        User user = userRepository.findById(event.getUserId())
                .orElse(null);

        if (user == null) {
            log.warn("User {} not found for order {}", event.getUserId(), event.getOrderId());
            UserNotFoundEvent notFoundEvent = new UserNotFoundEvent(
                    event.getOrderId(),
                    event.getUserId(),
                    "USER_NOT_FOUND",
                    LocalDateTime.now()
            );
            userEventProducer.sendUserNotFound(notFoundEvent);
            return;
        }

        // User exists, validate
        log.info("User {} validated for order {}", event.getUserId(), event.getOrderId());
        UserValidatedEvent validatedEvent = new UserValidatedEvent(
                event.getOrderId(),
                event.getUserId(),
                true,
                LocalDateTime.now()
        );
        userEventProducer.sendUserValidated(validatedEvent);
    }
}


