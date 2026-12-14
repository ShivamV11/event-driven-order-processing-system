
package com.example.inventory_service.consumer;

import com.example.inventory_service.dto.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(OrderEventConsumer.class);

    @KafkaListener(
            topics = "order-created",
            groupId = "inventory-service-group"
    )
    public void consumeOrderCreatedEvent(OrderCreatedEvent event) {

        log.info("Order event received successfully!");

        log.info("Order ID: {}", event.getOrderId());
        log.info("Customer ID: {}", event.getCustomerId());
        log.info("Product ID: {}", event.getProductId());
        log.info("Quantity: {}", event.getQuantity());
        log.info("Amount: {}", event.getAmount());
        log.info("Status: {}", event.getStatus());
        log.info("Created At: {}", event.getCreatedAt());
        log.info("____________________________________________");
    }
}
