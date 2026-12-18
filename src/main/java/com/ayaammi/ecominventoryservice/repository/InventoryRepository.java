package com.ayaammi.ecominventoryservice.repository;

import com.ayaammi.ecominventoryservice.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
}
