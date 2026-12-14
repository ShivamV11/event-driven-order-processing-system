package com.example.order_service.event;


import java.math.BigDecimal;
import java.time.Instant;

public class OrderCreatedEvent {

    private Long orderId;
    private Long customerId;
    private Long productId;
    private Integer quantity;
    private BigDecimal amount;
    private String status;
    private Instant createdAt;

    public OrderCreatedEvent() {
    }

    public OrderCreatedEvent(
            Long orderId,
            Long customerId,
            Long productId,
            Integer quantity,
            BigDecimal amount,
            String status,
            Instant createdAt) {

        this.orderId = orderId;
        this.customerId = customerId;
        this.productId = productId;
        this.quantity = quantity;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getProductId() {
        return productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
    //setters 
    public void setOrderId(Long orderId) {
    this.orderId = orderId;
}

public void setCustomerId(Long customerId) {
    this.customerId = customerId;
}

public void setProductId(Long productId) {
    this.productId = productId;
}

public void setQuantity(Integer quantity) {
    this.quantity = quantity;
}

public void setAmount(BigDecimal amount) {
    this.amount = amount;
}

public void setStatus(String status) {
    this.status = status;
}

public void setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
}
}

