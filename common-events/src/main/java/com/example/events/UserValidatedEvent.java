package com.example.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserValidatedEvent {
    private Long orderId;
    private Long userId;
    private boolean valid;
    private LocalDateTime timestamp;
}


