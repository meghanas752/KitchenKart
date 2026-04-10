package com.kitchenkart.repository;

import com.kitchenkart.model.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    
    // Finds the inventory record linked to a specific menu item
    Optional<InventoryItem> findByMenuItemItemId(Long itemId);
}