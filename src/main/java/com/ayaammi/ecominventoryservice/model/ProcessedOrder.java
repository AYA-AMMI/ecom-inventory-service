package com.ayaammi.ecominventoryservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "processed_orders")
public class ProcessedOrder {

    @Id
    @Column(nullable = false, unique = true)
    private String orderNumber;

    private LocalDateTime processedAt;

    public ProcessedOrder() {}

    public ProcessedOrder(String orderNumber, LocalDateTime processedAt) {
        this.orderNumber = orderNumber;
        this.processedAt = processedAt;
    }

    public String getOrderNumber() { return orderNumber; }
    public LocalDateTime getProcessedAt() { return processedAt; }
}
