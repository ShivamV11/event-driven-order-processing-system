
package com.example.order_service.producer;

import com.example.order_service.event.OrderCreatedEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class OrderEventProducer {

    private static final Logger log =
            LoggerFactory.getLogger(OrderEventProducer.class);

    private static final String TOPIC = "order-created";

    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    public OrderEventProducer(
            KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<Void> publishOrderCreatedEvent(
            OrderCreatedEvent event) {

        log.info("Publishing OrderCreatedEvent. OrderId: {}",
                event.getOrderId());

        return kafkaTemplate.send(
                TOPIC,
                String.valueOf(event.getOrderId()),
                event
        ).thenAccept(result -> {

            log.info(
                    "Order event published successfully. OrderId: {}, Topic: {}, Partition: {}, Offset: {}",
                    event.getOrderId(),
                    result.getRecordMetadata().topic(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset()
            );

        }).whenComplete((result, exception) -> {

            if (exception != null) {
                log.error(
                        "Failed to publish OrderCreatedEvent. OrderId: {}",
                        event.getOrderId(),
                        exception
                );
            }
        });
    }
}
