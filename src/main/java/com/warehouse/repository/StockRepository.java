package com.warehouse.repository;

import com.warehouse.entity.Product;
import com.warehouse.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StockRepository extends JpaRepository<Stock, Integer> {
    Optional<Stock> findByProduct(Product product);

    // find stocks with exact quantity
    List<Stock> findByQuantity(int quantity);

    // find stocks where quantity <= qty
    List<Stock> findByQuantityLessThanEqual(int qty);

    // convenience: find stocks where quantity < qty (if you need)
    List<Stock> findByQuantityLessThan(int qty);
}
