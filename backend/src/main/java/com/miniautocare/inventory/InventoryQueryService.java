package com.miniautocare.inventory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryQueryService {

    private final InventoryItemRepository repo;

    public InventoryQueryService(InventoryItemRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public long lowStockCount() {
        return repo.lowStockCount();
    }
}