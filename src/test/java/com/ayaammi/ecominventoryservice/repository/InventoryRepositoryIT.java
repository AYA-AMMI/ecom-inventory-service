package com.ayaammi.ecominventoryservice.repository;

import com.ayaammi.ecominventoryservice.model.Inventory;
import com.ayaammi.ecominventoryservice.model.ProcessedOrder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class InventoryRepositoryIT {

    @Container
    @ServiceConnection
    static MySQLContainer mysql = new MySQLContainer("mysql:8.4.9");

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ProcessedOrderRepository processedOrderRepository;

    @Test
    void shouldPersistAndFindInventoryBySkuCode() {
        // given
        Inventory item = new Inventory("CLAV-IT-01", 25);

        // when
        inventoryRepository.save(item);
        Optional<Inventory> found = inventoryRepository.findById("CLAV-IT-01");

        // then
        assertTrue(found.isPresent());
        assertEquals(25, found.get().getQuantity());
    }

    @Test
    void shouldTrackProcessedOrderByOrderNumber() {
        // given
        ProcessedOrder processed = new ProcessedOrder("ORD-IT-999", LocalDateTime.now());

        // when
        processedOrderRepository.save(processed);

        // then
        assertTrue(processedOrderRepository.existsById("ORD-IT-999"));
    }
}
