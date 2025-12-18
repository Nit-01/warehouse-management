package com.warehouse.service;

import com.warehouse.entity.Product;
import com.warehouse.entity.Stock;
import com.warehouse.entity.StockTransaction;
import com.warehouse.repository.ProductRepository;
import com.warehouse.repository.StockRepository;
import com.warehouse.repository.StockTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StockService {

    @Autowired
    private StockRepository stockRepo;

    @Autowired
    private ProductRepository productRepo;

    @Autowired
    private StockTransactionRepository txnRepo;

    // ✅ Fetch all stock items
    public List<Stock> getAllStock() {
        return stockRepo.findAll();
    }

    // ✅ Get all stocks where quantity <= reorder level
    public List<Stock> getLowStock() {
        return stockRepo.findAll().stream()
                .filter(s -> {
                    if (s.getProduct() == null) return false;

                    // handle both Integer and int reorderLevel safely
                    Integer rl = null;
                    try {
                        rl = s.getProduct().getReorderLevel();
                    } catch (Exception e) {
                        // ignore
                    }

                    if (rl == null) return false;
                    return s.getQuantity() <= rl;
                })
                .collect(Collectors.toList());
    }

    // ✅ Get items that are completely out of stock (quantity == 0)
    public List<Stock> getOutNow() {
        return stockRepo.findByQuantity(0);
    }

    // ✅ Get products that were once in stock but now zero
    public List<Product> getProductsWereInStockBeforeNowZero() {
        return stockRepo.findByQuantity(0).stream()
                .map(Stock::getProduct)
                .filter(p -> p != null && txnRepo.existsByProductAndNewQuantityGreaterThan(p, 0))
                .collect(Collectors.toList());
    }

    // ✅ Add stock (IN)
    @Transactional
    public Stock addStock(Integer productId, int quantity, String note) {
        if (productId == null) throw new IllegalArgumentException("Product ID is required");
        if (quantity < 0) throw new IllegalArgumentException("Quantity must be >= 0");

        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        Stock stock = stockRepo.findByProduct(product).orElseGet(() -> {
            Stock s = new Stock();
            s.setProduct(product);
            s.setQuantity(0);
            return stockRepo.save(s);
        });

        int newQty = stock.getQuantity() + quantity;
        stock.setQuantity(newQty);
        Stock saved = stockRepo.save(stock);

        StockTransaction tx = new StockTransaction();
        tx.setProduct(product);
        tx.setChangeValue(quantity);
        tx.setNewQuantity(newQty);
        tx.setType("IN");
        tx.setNote(note == null ? "" : note);
        tx.setCreatedAt(LocalDateTime.now());
        txnRepo.save(tx);

        return saved;
    }

    // ✅ Remove stock (OUT)
    @Transactional
    public Stock removeStock(Integer productId, int quantity, String note) {
        if (productId == null) throw new IllegalArgumentException("Product ID is required");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be > 0");

        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        Stock stock = stockRepo.findByProduct(product)
                .orElseThrow(() -> new IllegalStateException("No stock record found for product: " + productId));

        if (stock.getQuantity() < quantity) {
            throw new IllegalStateException("Insufficient stock (have=" + stock.getQuantity() + ", need=" + quantity + ")");
        }

        int newQty = stock.getQuantity() - quantity;
        stock.setQuantity(newQty);
        Stock saved = stockRepo.save(stock);

        StockTransaction tx = new StockTransaction();
        tx.setProduct(product);
        tx.setChangeValue(-quantity);
        tx.setNewQuantity(newQty);
        tx.setType("OUT");
        tx.setNote(note == null ? "" : note);
        tx.setCreatedAt(LocalDateTime.now());
        txnRepo.save(tx);

        return saved;
    }
}
