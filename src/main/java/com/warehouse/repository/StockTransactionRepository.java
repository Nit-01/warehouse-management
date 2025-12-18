package com.warehouse.repository;

import com.warehouse.entity.Product;
import com.warehouse.entity.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockTransactionRepository extends JpaRepository<StockTransaction, Integer> {
    // returns true if there exists a transaction for the product with newQuantity > qty
    boolean existsByProductAndNewQuantityGreaterThan(Product product, int qty);
}
