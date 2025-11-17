package com.example.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentReservedEvent {
    private Long orderId;
    private Long userId;
    private Double amount;
    private String paymentId;
    private boolean reserved;
    private LocalDateTime timestamp;
}


