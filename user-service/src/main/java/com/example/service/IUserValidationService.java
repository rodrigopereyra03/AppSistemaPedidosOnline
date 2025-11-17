package com.example.service;

import com.example.events.OrderCreatedEvent;

public interface IUserValidationService {
    void validateUserForOrder(OrderCreatedEvent event);
}


