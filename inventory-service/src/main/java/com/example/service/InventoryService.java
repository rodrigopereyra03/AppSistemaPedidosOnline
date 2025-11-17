package com.example.service;


import com.example.events.OrderCreatedEvent;

public interface InventoryService {
    void processOrder(OrderCreatedEvent event);

}
