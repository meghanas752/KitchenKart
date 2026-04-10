package com.kitchenkart.controller;

import com.kitchenkart.model.MenuItem;
import com.kitchenkart.repository.MenuItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class CustomerController {

    @Autowired
    private MenuItemRepository menuItemRepository;

    // Home page
    @GetMapping("/")
    public String home() {
        return "index";
    }

    // Display the Customer Menu
    @GetMapping("/menu")
    public String showCustomerMenu(Model model) {
        // Only fetch items that you marked as "Available" in the Staff Dashboard
        List<MenuItem> availableItems = menuItemRepository.findByIsAvailableTrue();
        model.addAttribute("menuItems", availableItems);
        
        // Hardcoding customerId 1 and cartId 1 just for our testing bridge
        model.addAttribute("customerId", 1L); 
        model.addAttribute("cartId", 1L);

        return "customer/menu"; // Maps to customer/menu.html
    }
}