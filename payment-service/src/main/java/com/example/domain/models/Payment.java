package com.example.domain.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long orderId;
    private Long userId;
    private Double amount;
    private String status; // PENDING, RESERVED, REJECTED, COMPLETED
    private String paymentId; //gateway ID
    private String reason;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


