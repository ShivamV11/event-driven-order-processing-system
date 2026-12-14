package com.example.inventory_service.repository;

import com.example.inventory_service.entity.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

import java.util.Optional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProcessedEventRepository
        extends JpaRepository<ProcessedEvent, Long> {

    Optional<ProcessedEvent> findByOrderId(Long orderId);
    List<ProcessedEvent> findAllByOrderByProcessedAtDesc();

    @Modifying
    @Query(value = """
        INSERT INTO processed_events (order_id, processed_at)
        VALUES (:orderId, CURRENT_TIMESTAMP)
        ON CONFLICT (order_id) DO NOTHING
        """, nativeQuery = true)
    int insertIfAbsent(@Param("orderId") Long orderId);
}