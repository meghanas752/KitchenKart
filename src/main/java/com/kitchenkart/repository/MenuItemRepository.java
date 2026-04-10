package com.kitchenkart.repository;

import com.kitchenkart.model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    
    // Finds all menu items belonging to a specific restaurant
    List<MenuItem> findByRestaurantRestaurantId(Long restaurantId);
    
    // Finds only the items that are currently marked as available
    List<MenuItem> findByIsAvailableTrue();
}