package com.ayaammi.ecominventoryservice.repository;

import com.ayaammi.ecominventoryservice.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RestController;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, String> {
}
