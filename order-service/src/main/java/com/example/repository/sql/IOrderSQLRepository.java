package com.example.repository.sql;

import com.example.domain.models.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IOrderSQLRepository extends JpaRepository<Order, Long> {
}
