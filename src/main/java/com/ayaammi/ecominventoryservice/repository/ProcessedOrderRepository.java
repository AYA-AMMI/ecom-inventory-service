package com.ayaammi.ecominventoryservice.repository;

import com.ayaammi.ecominventoryservice.model.ProcessedOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedOrderRepository extends JpaRepository<ProcessedOrder, String> {
}
