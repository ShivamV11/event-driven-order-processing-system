
package com.example.inventory_service.service;

import com.example.inventory_service.dto.InventoryResponse;
import com.example.inventory_service.entity.Inventory;
import com.example.inventory_service.repository.InventoryRepository;
import com.example.inventory_service.dto.CreateInventoryRequest;

import com.example.inventory_service.entity.ProcessedEvent;
import com.example.inventory_service.repository.ProcessedEventRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.inventory_service.dto.ProcessedEventResponse;
import java.util.List;

@Service
public class InventoryService {

    private static final Logger log =
            LoggerFactory.getLogger(InventoryService.class);

    private final InventoryRepository inventoryRepository;
    private final ProcessedEventRepository processedEventRepository;

    public InventoryService(
            InventoryRepository inventoryRepository,
            ProcessedEventRepository processedEventRepository) {

        this.inventoryRepository = inventoryRepository;
        this.processedEventRepository = processedEventRepository;
    }


    @Transactional
    public InventoryResponse createInventory(CreateInventoryRequest request) {

        if (inventoryRepository.findByProductId(request.getProductId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Inventory already exists for productId: " + request.getProductId()
            );
        }

        Inventory inventory = new Inventory(
                request.getProductId(),
                request.getAvailableQuantity()
        );

        Inventory savedInventory = inventoryRepository.save(inventory);

        log.info(
                "Inventory created. ProductId: {}, AvailableQuantity: {}",
                savedInventory.getProductId(),
                savedInventory.getAvailableQuantity()
        );

        return new InventoryResponse(
                savedInventory.getProductId(),
                savedInventory.getAvailableQuantity()
        );
    }


    @Transactional
    public void deductStock(Long orderId, Long productId, Integer quantity) {

        log.info("Processing inventory deduction. OrderId: {}, ProductId: {}, Quantity: {}",
                orderId, productId, quantity);

        // Step 1: Atomically claim this order event
        int inserted = processedEventRepository.insertIfAbsent(orderId);

        // Step 2: If already processed, skip duplicate
        if (inserted == 0) {
            log.warn("Duplicate event detected. Skipping deduction. OrderId: {}", orderId);
            return;
        }

        // Step 1: Check whether this order was already processed
//        if (processedEventRepository.findByOrderId(orderId).isPresent()) {
//
//            log.warn("Duplicate event detected. Skipping inventory deduction. OrderId: {}",
//                    orderId);
//
//            return;
//        }

        // Step 2: Find inventory
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Inventory not found for productId: " + productId));

        // Step 3: Check available stock
        if (inventory.getAvailableQuantity() < quantity) {

            log.warn("Insufficient stock. ProductId: {}, Available: {}, Requested: {}",
                    productId, inventory.getAvailableQuantity(), quantity);

            throw new IllegalStateException(
                    "Insufficient stock for productId: " + productId);
        }

        // Step 4: Deduct inventory
        int remainingQuantity = inventory.getAvailableQuantity() - quantity;

        inventory.setAvailableQuantity(remainingQuantity);
        inventoryRepository.save(inventory);

        // Step 5: Record successfully processed order
//        ProcessedEvent processedEvent = new ProcessedEvent(orderId);
//        processedEventRepository.save(processedEvent);

        log.info("Inventory deducted and event recorded successfully. OrderId: {}, RemainingStock: {}",
                orderId, remainingQuantity);
    }

    public InventoryResponse getInventory(Long productId) {

        Inventory inventory = inventoryRepository
                .findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Inventory not found for productId: " + productId
                ));

        return new InventoryResponse(
                inventory.getProductId(),
                inventory.getAvailableQuantity()
        );
    }

    public List<ProcessedEventResponse> getProcessedEvents() {

        return processedEventRepository
                .findAllByOrderByProcessedAtDesc()
                .stream()
                .map(event -> new ProcessedEventResponse(
                        event.getOrderId(),
                        event.getProcessedAt()
                ))
                .toList();
    }
}
