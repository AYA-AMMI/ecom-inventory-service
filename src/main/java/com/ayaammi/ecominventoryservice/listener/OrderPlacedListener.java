package com.ayaammi.ecominventoryservice.listener;


import com.ayaammi.ecominventoryservice.config.RabbitMQConfig;
import com.ayaammi.ecominventoryservice.event.OrderPlacedEvent;
import com.ayaammi.ecominventoryservice.model.Inventory;
import com.ayaammi.ecominventoryservice.repository.InventoryRepository;

import main.java.com.ayaammi.ecominventoryservice.model.ProcessedOrder;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderPlacedListener {

    private static final Logger log = LoggerFactory.getLogger(OrderPlacedListener.class);
    private final InventoryRepository inventoryRepository;

    public OrderPlacedListener(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.INVENTORY_QUEUE)
    @Transactional
    public void handleOrderPlaced(OrderPlacedEvent event) {
        Inventory inventory = inventoryRepository.findById(event.skuCode())
                .orElseThrow(() -> new IllegalStateException("SKU introuvable : " + event.skuCode()));
        int updatedQuantity = Math.max(0, inventory.getQuantity() - event.quantity());
        inventory.setQuantity(updatedQuantity);
        inventoryRepository.save(inventory);
        log.info("Stock mis à jour pour {} : {} -> {}", event.skuCode(), updatedQuantity + event.quantity(),
                updatedQuantity);
    }
    
    @RabbitListener(queues = RabbitMQConfig.INVENTORY_QUEUE)
@Transactional
public void handleOrderPlaced(OrderPlacedEvent event) {
    // 1. Idempotence : si déjà traité, on ignore sans erreur ni retrait
    if (processedOrderRepository.existsById(event.orderNumber())) {
        log.warn("Commande {} déjà traitée, événement ignoré (idempotence).", event.orderNumber());
        return;
    }

    // 2. Lecture du stock et vérification stricte (plus de Math.max)
    Inventory inventory = inventoryRepository.findById(event.skuCode())
            .orElseThrow(() -> new IllegalStateException("SKU introuvable : " + event.skuCode()));

    if (inventory.getQuantity() < event.quantity()) {
        throw new InsufficientStockException(
                "Stock insuffisant pour " + event.skuCode() + " (disponible=" + inventory.getQuantity() + ", demandé=" + event.quantity() + ")"
        );
    }

    // 3. Décrémentation + trace dans la même transaction SQL
    inventory.setQuantity(inventory.getQuantity() - event.quantity());
    inventoryRepository.save(inventory);
    processedOrderRepository.save(new ProcessedOrder(event.orderNumber(), LocalDateTime.now()));

    log.info("Stock mis à jour pour {} (commande {}) : nouveau stock = {}",
            event.skuCode(), event.orderNumber(), inventory.getQuantity());
}

}
