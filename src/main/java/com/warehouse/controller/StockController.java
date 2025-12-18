package com.warehouse.controller;

import com.warehouse.entity.Stock;
import com.warehouse.entity.Product;
import com.warehouse.service.StockService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    private final StockService svc;

    public StockController(StockService svc) {
        this.svc = svc;
    }

    private Integer parseInt(Object val) {
        if (val == null) return null;
        if (val instanceof Number) return ((Number) val).intValue();
        try { return Integer.parseInt(val.toString()); } catch (Exception e) { return null; }
    }

    @PostMapping("/in")
    public ResponseEntity<?> addStock(@RequestBody Map<String, Object> body) {
        try {
            Integer productId = parseInt(body.get("productId"));
            Integer qty = parseInt(body.get("quantity"));
            String note = body.getOrDefault("note", "").toString();

            if (productId == null || qty == null || qty < 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "productId and non-negative quantity are required"));
            }

            Stock s = svc.addStock(productId, qty, note);
            return ResponseEntity.ok(s);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(500).body(Map.of("error", "Internal error", "details", ex.getMessage()));
        }
    }

    @PostMapping("/out")
    public ResponseEntity<?> removeStock(@RequestBody Map<String, Object> body) {
        try {
            Integer productId = parseInt(body.get("productId"));
            Integer qty = parseInt(body.get("quantity"));
            String note = body.getOrDefault("note", "").toString();

            if (productId == null || qty == null || qty <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "productId and positive quantity are required"));
            }

            Stock s = svc.removeStock(productId, qty, note);
            return ResponseEntity.ok(s);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(500).body(Map.of("error", "Internal error", "details", ex.getMessage()));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<Stock>> all() {
        return ResponseEntity.ok(svc.getAllStock());
    }

    @GetMapping("/low")
    public ResponseEntity<List<Stock>> low() {
        return ResponseEntity.ok(svc.getLowStock());
    }

    @GetMapping("/out-now")
    public ResponseEntity<List<Stock>> outNow() {
        return ResponseEntity.ok(svc.getOutNow());
    }

    @GetMapping("/was-in-stock-before")
    public ResponseEntity<List<Product>> wasInStockBefore() {
        return ResponseEntity.ok(svc.getProductsWereInStockBeforeNowZero());
    }
}
