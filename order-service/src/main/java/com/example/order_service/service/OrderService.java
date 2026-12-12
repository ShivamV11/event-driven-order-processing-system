package com.example.order_service.service;





import com.example.order_service.dto.CreateOrderRequest;
import com.example.order_service.entity.Order;
import com.example.order_service.event.OrderCreatedEvent;
import com.example.order_service.producer.OrderEventProducer;
import com.example.order_service.repository.OrderRepository;

import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;

@Service
public class OrderService {
    private static final Logger log =
            LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    public OrderService(
            OrderRepository orderRepository,
            OrderEventProducer orderEventProducer) {

        this.orderRepository = orderRepository;
        this.orderEventProducer = orderEventProducer;
    }

    public CompletableFuture<Order> createOrder(
            CreateOrderRequest request) {
        log.info("Received order request for customerId: {}",
                request.getCustomerId());
        // 1. Create order entity
        Order order = new Order(
                request.getCustomerId(),
                request.getProductId(),
                request.getQuantity(),
                request.getAmount()
        );
        log.info("Order entity created for productId: {}",
                request.getProductId());

        // 2. Save order in PostgreSQL
        Order savedOrder = orderRepository.save(order);
        log.info("Order saved successfully. OrderId: {}, Status: {}",
                savedOrder.getId(),
                savedOrder.getStatus());

        // 3. Create Kafka event
        OrderCreatedEvent event = new OrderCreatedEvent(
                savedOrder.getId(),
                savedOrder.getCustomerId(),
                savedOrder.getProductId(),
                savedOrder.getQuantity(),
                savedOrder.getAmount(),
                savedOrder.getStatus(),
                Instant.now()
        );
        log.info("OrderCreatedEvent created for OrderId: {}",
                savedOrder.getId());
        // 4. Publish Kafka event
        log.info("Publishing OrderCreatedEvent to Kafka. OrderId: {}",
                savedOrder.getId());

        // 4. Publish event
        return orderEventProducer
                .publishOrderCreatedEvent(event)
                .thenApply(result -> {
                    log.info(
                            "OrderCreatedEvent published successfully. OrderId: {}",
                            savedOrder.getId()
                    );
                    return savedOrder;
                })
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error(
                                "Failed to publish OrderCreatedEvent. OrderId: {}",
                                savedOrder.getId(),
                                exception
                        );
                    }
                });
    }
}
