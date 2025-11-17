package com.example.repository.sql;

import com.example.domain.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IProductSQLRepository extends JpaRepository<Product, Long> {


}
