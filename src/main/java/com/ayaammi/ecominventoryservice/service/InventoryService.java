package com.ayaammi.ecominventoryservice.service;

import com.ayaammi.ecominventoryservice.model.Inventory;
import com.ayaammi.ecominventoryservice.repository.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class InventoryService {
    @Autowired
    InventoryRepository repository;

    public Inventory checkStock(String skuCode) {
        Optional<Inventory> inventory = repository.findById(skuCode);
        return inventory.get();
    }

    public String addProduct(Inventory inventory) {
        repository.save(inventory);
        return "Product added";
    }

    public String updateProduct(Inventory inventory) {
        repository.save(inventory);
        return "Product updated";
    }
    public String deleteProduct(String skuCode){
        repository.deleteById(skuCode);
        return "Product Deleted";
    }
}
