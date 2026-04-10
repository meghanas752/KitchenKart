package com.kitchenkart.controller;

import com.kitchenkart.model.InventoryItem;
import com.kitchenkart.model.MenuItem;
import com.kitchenkart.model.Restaurant;
import com.kitchenkart.repository.InventoryItemRepository;
import com.kitchenkart.repository.MenuItemRepository;
import com.kitchenkart.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/staff")
public class RestaurantController {

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private InventoryItemRepository inventoryRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    // 1. Display the Staff Dashboard
    // 1. Display the Staff Dashboard
    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        // Safely get the first restaurant, or create it if the DB is completely empty
        Restaurant restaurant = restaurantRepository.findAll().stream().findFirst().orElseGet(() -> {
            Restaurant newRest = new Restaurant();
            newRest.setName("KitchenKart Central");
            newRest.setIsOpen(true);
            return restaurantRepository.save(newRest);
        });

        List<MenuItem> menuItems = menuItemRepository.findAll();
        List<InventoryItem> inventoryItems = inventoryRepository.findAll();

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("menuItems", menuItems);
        model.addAttribute("inventoryItems", inventoryItems);

        return "staff/dashboard"; 
    }

    // 2. Handle adding a new Menu Item and its initial Inventory
    @PostMapping("/menu/add")
    public String addMenuItem(@RequestParam String name,
                              @RequestParam String description,
                              @RequestParam double price,
                              @RequestParam String category,
                              @RequestParam int initialStock) {
        
        // Dynamically grab that same first restaurant instead of hardcoding 101L
        Restaurant restaurant = restaurantRepository.findAll().get(0);

        // Create and save the dish
        MenuItem newItem = new MenuItem();
        newItem.setName(name);
        newItem.setDescription(description);
        newItem.setPrice(price);
        newItem.setCategory(category);
        newItem.setIsAvailable(true);
        newItem.setRestaurant(restaurant);
        menuItemRepository.save(newItem);

        // Create and save the linked inventory
        InventoryItem newInventory = new InventoryItem();
        newInventory.setStockQty(initialStock);
        newInventory.setReorderLevel(5); 
        newInventory.setMenuItem(newItem);
        newInventory.setRestaurant(restaurant);
        inventoryRepository.save(newInventory);

        return "redirect:/staff/dashboard";
    }

    // 3. Toggle dish availability
    @PostMapping("/menu/{id}/toggle")
    public String toggleAvailability(@PathVariable Long id) {
        MenuItem item = menuItemRepository.findById(id).orElseThrow();
        item.setIsAvailable(!item.getIsAvailable()); // Flip the boolean
        menuItemRepository.save(item);
        
        return "redirect:/staff/dashboard";
    }
}