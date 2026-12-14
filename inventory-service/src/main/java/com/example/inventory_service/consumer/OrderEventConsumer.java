
package com.example.inventory_service.consumer;

import com.example.inventory_service.dto.OrderCreatedEvent;
import com.example.inventory_service.service.InventoryService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(OrderEventConsumer.class);

    private final InventoryService inventoryService;

    public OrderEventConsumer(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @KafkaListener(topics = "order-created")
    public void consumeOrderCreatedEvent(OrderCreatedEvent event) {

        log.info(
                "OrderCreatedEvent received. OrderId: {}, ProductId: {}, Quantity: {}",
                event.getOrderId(),
                event.getProductId(),
                event.getQuantity()
        );

        // Deduct inventory
        inventoryService.deductStock(
                event.getOrderId(),
                event.getProductId(),
                event.getQuantity()
        );

        log.info(
                "Order processed successfully by Inventory Service. OrderId: {}",
                event.getOrderId()
        );
    }
}
