package com.ayaammi.ecominventoryservice.integration;

import com.ayaammi.ecominventoryservice.config.RabbitMQConfig;
import com.ayaammi.ecominventoryservice.event.OrderPlacedEvent;
import com.ayaammi.ecominventoryservice.model.Inventory;
import com.ayaammi.ecominventoryservice.repository.InventoryRepository;
import com.ayaammi.ecominventoryservice.repository.ProcessedOrderRepository;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbitmq.client.RabbitAmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:8180/realms/ecom/protocol/openid-connect/certs"
})
@Testcontainers
class InventoryMessagingIT {

    @Container
    @ServiceConnection
    static MySQLContainer mysql = new MySQLContainer("mysql:8.4.9");

    @Container
    @ServiceConnection
    static RabbitMQContainer rabbitmq = new RabbitMQContainer("rabbitmq:4.0-management-alpine");

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ProcessedOrderRepository processedOrderRepository;

    @Autowired
    private RabbitAmqpTemplate rabbitAmqpTemplate;

    @BeforeEach
    void setUp() {
        processedOrderRepository.deleteAll();
        inventoryRepository.deleteAll();
        inventoryRepository.save(new Inventory("CLAV-MSG-01", 10));
    }

    @Test
    void shouldDecrementStockWhenOrderPlacedEventIsConsumed() {
        // given
        OrderPlacedEvent event = new OrderPlacedEvent("ORD-MSG-100", "CLAV-MSG-01", 4, LocalDateTime.now());

        // when
        rabbitAmqpTemplate.convertAndSend(RabbitMQConfig.INVENTORY_QUEUE, event);

        // then
        Awaitility.await()
                .atMost(Duration.ofSeconds(10))
                .untilAsserted(() -> {
                    Inventory updated = inventoryRepository.findById("CLAV-MSG-01").orElseThrow();
                    assertEquals(6, updated.getQuantity());
                    assertTrue(processedOrderRepository.existsById("ORD-MSG-100"));
                });
    }
}
