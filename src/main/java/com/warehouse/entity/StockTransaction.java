package com.warehouse.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing a single stock transaction (IN / OUT).
 */
@Entity
@Table(name = "stock_transaction")
public class StockTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // link to product table
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // e.g. +10 for IN, -5 for OUT
    @Column(name = "change_value")
    private Integer changeValue;

    // quantity after the transaction
    @Column(name = "new_quantity")
    private Integer newQuantity;

    // "IN" or "OUT"
    @Column(name = "type")
    private String type;

    @Column(name = "note")
    private String note;

    // timestamp (auto-set on persist)
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public StockTransaction() {}

    // --- lifecycle callback to set createdAt automatically ---
    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    // --- getters & setters ---

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Integer getChangeValue() {
        return changeValue;
    }

    public void setChangeValue(Integer changeValue) {
        this.changeValue = changeValue;
    }

    public Integer getNewQuantity() {
        return newQuantity;
    }

    public void setNewQuantity(Integer newQuantity) {
        this.newQuantity = newQuantity;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // optional setter — you can still set manually if needed
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
