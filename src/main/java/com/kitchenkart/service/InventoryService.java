package com.kitchenkart.service;

import com.kitchenkart.event.OrderPlacedEvent;
import com.kitchenkart.model.InventoryItem;
import com.kitchenkart.repository.InventoryItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

@Service
public class InventoryService {

    @Autowired
    private InventoryItemRepository inventoryRepo;

    // This annotation makes this method the "Observer"
    @EventListener
    @Transactional
    public void handleOrderPlacedEvent(OrderPlacedEvent event) {
        Map<Long, Integer> items = event.getOrderedItems();

        for (Map.Entry<Long, Integer> entry : items.entrySet()) {
            Long menuItemId = entry.getKey();
            Integer quantityOrdered = entry.getValue();

            Optional<InventoryItem> inventoryOpt = inventoryRepo.findByMenuItemItemId(menuItemId);
            
            if (inventoryOpt.isPresent()) {
                InventoryItem inventory = inventoryOpt.get();
                
                // Deduct the stock (passing a negative quantity)
                inventory.updateStock(-quantityOrdered); 
                inventoryRepo.save(inventory);

                // Trigger Reorder Alert
                if (inventory.getStockQty() <= inventory.getReorderLevel()) { 
                    triggerReorderAlert(inventory);
                }
            }
        }
    }

    private void triggerReorderAlert(InventoryItem item) {
        // For now, we will log this to the console. 
        // Later, this could send an email or push a notification to the Admin Dashboard.
        System.out.println("⚠️ ALERT: Low stock for Inventory ID: " + item.getInventoryId());
        System.out.println("Current Stock: " + item.getStockQty() + " | Reorder Level: " + item.getReorderLevel());
    }
}