package com.example.inventory_service.dto;

import java.time.Instant;

public class ProcessedEventResponse {

    private Long orderId;
    private Instant processedAt;

    public ProcessedEventResponse(Long orderId, Instant processedAt) {
        this.orderId = orderId;
        this.processedAt = processedAt;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }
}