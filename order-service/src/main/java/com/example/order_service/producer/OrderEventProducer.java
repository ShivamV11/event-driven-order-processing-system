package com.example.order_service.producer;

import com.example.order_service.event.OrderCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class OrderEventProducer {

    private static final String TOPIC = "order-created";

    private final KafkaTemplate<String, OrderCreatedEvent>
            kafkaTemplate;

    public OrderEventProducer(
            KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<Void> publishOrderCreatedEvent(
            OrderCreatedEvent event) {

        return kafkaTemplate.send(
                TOPIC,
                String.valueOf(event.getOrderId()),
                event
        ).thenAccept(result -> {
            System.out.println(
                    "Order event published successfully. Order ID: "
                            + event.getOrderId()
                            + ", Partition: "
                            + result.getRecordMetadata().partition()
                            + ", Offset: "
                            + result.getRecordMetadata().offset()
            );
        });
    }
}

