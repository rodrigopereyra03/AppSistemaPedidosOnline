package com.example.repository.sql;

import com.example.domain.models.Product;
import com.example.repository.IProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ProductSQLRepository implements IProductRepository {
    private final IProductSQLRepository iProductSQLRepository;

    @Override
    public Optional<Product> findById(Long id) {
        return iProductSQLRepository.findById(id);
    }

    @Override
    public Product save(Product product) {
        return iProductSQLRepository.save(product);
    }
}
