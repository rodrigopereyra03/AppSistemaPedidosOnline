package com.example.service;

import com.example.api.dto.CreateOrderRequest;
import com.example.api.dto.OrderResponse;
import com.example.domain.models.Order;

public interface IOrderService {
    OrderResponse createOrder(CreateOrderRequest request);

}
