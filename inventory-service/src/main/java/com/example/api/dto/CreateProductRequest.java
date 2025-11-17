package com.example.api.dto;

import lombok.Data;

@Data
public class CreateProductRequest {
    private String name;
    private Integer stock;
}
