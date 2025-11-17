package com.example.repository;

import com.example.domain.models.Product;

import java.util.Optional;

public interface IProductRepository {
    Optional<Product> findById(Long id);

    Product save(Product product);
}
