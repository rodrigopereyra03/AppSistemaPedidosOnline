package com.example.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryRejectedEvent {
    private Long orderId;
    private Long productId;
    private Integer quantity;
    private String reason;
    private Integer availableStock;
    private LocalDateTime timestamp;
}


