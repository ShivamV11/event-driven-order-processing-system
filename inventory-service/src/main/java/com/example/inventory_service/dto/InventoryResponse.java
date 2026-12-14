
package com.example.inventory_service.dto;

public class InventoryResponse {

    private Long productId;
    private Integer availableQuantity;

    public InventoryResponse(Long productId, Integer availableQuantity) {
        this.productId = productId;
        this.availableQuantity = availableQuantity;
    }

    public Long getProductId() {
        return productId;
    }

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }
}
