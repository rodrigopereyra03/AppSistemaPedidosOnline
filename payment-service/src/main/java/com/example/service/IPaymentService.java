package com.example.service;

import com.example.events.OrderCreatedEvent;

public interface IPaymentService {
    void processOrderPayment(OrderCreatedEvent event);
}


