package com.himanshu.ecommerce.inventory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class InventoryService {

    private final InventoryRepository repository;

    public InventoryService(InventoryRepository repository) {
        this.repository = repository;
    }

    public Inventory get(String productId) {
        return repository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("No inventory for product " + productId));
    }

    public Inventory upsert(String productId, int stock) {
        Inventory inv = repository.findByProductId(productId).orElse(new Inventory(productId, stock));
        inv.setStock(stock);
        inv.setUpdatedAt(Instant.now());
        return repository.save(inv);
    }

    @Transactional
    public void reserve(String productId, int qty) {
        int updated = repository.decrement(productId, qty);
        if (updated == 0) {
            throw new RuntimeException("Insufficient stock for product " + productId);
        }
    }
}