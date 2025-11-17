package com.example.api.mappers;

import com.example.api.dto.CreateProductRequest;
import com.example.api.dto.ProductResponse;
import com.example.domain.models.Product;

public class ProductMapper {

    public static Product toEntity(CreateProductRequest request) {
        return Product.builder()
                .name(request.getName())
                .stock(request.getStock())
                .build();
    }

    public static ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .stock(product.getStock())
                .build();
    }

}
