package com.example.service;

import com.example.events.OrderCancelledEvent;
import com.example.events.OrderConfirmedEvent;

public interface INotificationService {
    void sendOrderConfirmedNotification(OrderConfirmedEvent event);
    void sendOrderCancelledNotification(OrderCancelledEvent event);
}


