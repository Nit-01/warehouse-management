package com.warehouse.service;

import com.warehouse.entity.Product;
import com.warehouse.entity.Stock;
import com.warehouse.repository.ProductRepository;
import com.warehouse.repository.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockRepository stockRepository;

    // ✅ Add product and auto-create 0-quantity stock
    public Product addProduct(Product p) {
        Product saved = productRepository.save(p);

        // Check if stock already exists for this product
        if (stockRepository.findByProduct(saved).isEmpty()) {
            Stock s = new Stock();
            s.setProduct(saved);
            s.setQuantity(0);
            stockRepository.save(s);
        }

        return saved;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(int id) {
        return productRepository.findById(id).orElse(null);
    }
}
