
package com.example.order_service.service;

import com.example.order_service.dto.CreateOrderRequest;
import com.example.order_service.entity.Order;
import com.example.order_service.entity.OutboxEvent;
import com.example.order_service.event.OrderCreatedEvent;
import com.example.order_service.repository.OrderRepository;
import com.example.order_service.repository.OutboxEventRepository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class OrderService {

    private static final Logger log =
            LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OrderService(
            OrderRepository orderRepository,
            OutboxEventRepository outboxEventRepository,
            ObjectMapper objectMapper) {

        this.orderRepository = orderRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Order createOrder(CreateOrderRequest request) {

        log.info("Received order request for customerId: {}",
                request.getCustomerId());

        // 1. Create order entity
        Order order = new Order(
                request.getCustomerId(),
                request.getProductId(),
                request.getQuantity(),
                request.getAmount()
        );

        // 2. Save order in PostgreSQL
        Order savedOrder = orderRepository.save(order);

        log.info("Order saved inside transaction. OrderId: {}",
                savedOrder.getId());

        // 3. Create event
        OrderCreatedEvent event = new OrderCreatedEvent(
                savedOrder.getId(),
                savedOrder.getCustomerId(),
                savedOrder.getProductId(),
                savedOrder.getQuantity(),
                savedOrder.getAmount(),
                savedOrder.getStatus(),
                Instant.now()
        );

        // 4. Convert event into JSON
        String payload;

        try {
            payload = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Failed to serialize OrderCreatedEvent",
                    exception
            );
        }

        // 5. Save event in outbox table
        OutboxEvent outboxEvent = new OutboxEvent(
                "ORDER",
                savedOrder.getId(),
                "ORDER_CREATED",
                payload
        );

        outboxEventRepository.save(outboxEvent);

        log.info("Outbox event saved successfully. OrderId: {}",
                savedOrder.getId());

        // 6. Return order; transaction commits after method completes
        return savedOrder;
    }
}
