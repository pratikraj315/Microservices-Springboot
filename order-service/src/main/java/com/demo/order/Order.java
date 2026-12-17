package com.demo.order;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "orders")   // "order" is a reserved SQL word
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long productId;
    private int quantity;
    private BigDecimal totalPrice;
    private String status;
    private Instant createdAt;

    protected Order() {}
    public Order(Long productId, int quantity, BigDecimal totalPrice, String status) {
        this.productId = productId; this.quantity = quantity;
        this.totalPrice = totalPrice; this.status = status; this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
