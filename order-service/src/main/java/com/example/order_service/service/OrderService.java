package com.example.order_service.service;




import com.example.order_service.dto.CreateOrderRequest;
import com.example.order_service.entity.Order;
import com.example.order_service.event.OrderCreatedEvent;
import com.example.order_service.producer.OrderEventProducer;
import com.example.order_service.repository.OrderRepository;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

@Service
public class OrderService {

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

        // 1. Create order entity
        Order order = new Order(
                request.getCustomerId(),
                request.getProductId(),
                request.getQuantity(),
                request.getAmount()
        );

        // 2. Save order in PostgreSQL
        Order savedOrder = orderRepository.save(order);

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

        // 4. Publish event
        return orderEventProducer
                .publishOrderCreatedEvent(event)
                .thenApply(result -> savedOrder);
    }
}
