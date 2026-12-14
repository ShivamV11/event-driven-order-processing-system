
package com.example.order_service.publisher;

import com.example.order_service.entity.OutboxEvent;
import com.example.order_service.event.OrderCreatedEvent;
import com.example.order_service.repository.OutboxEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class OutboxPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(OutboxPublisher.class);

    private static final String TOPIC = "order-created";

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OutboxPublisher(
            OutboxEventRepository outboxEventRepository,
            KafkaTemplate<String, Object> kafkaTemplate,
            ObjectMapper objectMapper) {

        this.outboxEventRepository = outboxEventRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {

        List<OutboxEvent> pendingEvents =
                outboxEventRepository
                        .findByStatusOrderByCreatedAtAsc("PENDING");

        for (OutboxEvent outboxEvent : pendingEvents) {

            try {
                // 1. Convert stored JSON into event object
                OrderCreatedEvent event =
                        objectMapper.readValue(
                                outboxEvent.getPayload(),
                                OrderCreatedEvent.class
                        );

                // 2. Publish event to Kafka
                kafkaTemplate.send(
                        TOPIC,
                        String.valueOf(outboxEvent.getAggregateId()),
                        event
                ).get(10, TimeUnit.SECONDS);

                // 3. Mark event as published after Kafka acknowledgement
                outboxEvent.markAsPublished();

                outboxEventRepository.save(outboxEvent);

                log.info(
                        "Outbox event published successfully. EventId: {}, OrderId: {}",
                        outboxEvent.getId(),
                        outboxEvent.getAggregateId()
                );

            } catch (Exception exception) {

                log.error(
                        "Failed to publish outbox event. EventId: {}, OrderId: {}",
                        outboxEvent.getId(),
                        outboxEvent.getAggregateId(),
                        exception
                );
            }
        }
    }
}
