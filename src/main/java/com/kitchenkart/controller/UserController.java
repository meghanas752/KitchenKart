package com.kitchenkart.controller;

import com.kitchenkart.model.Address;
import com.kitchenkart.model.User;
import com.kitchenkart.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;

import java.util.List;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * User profile page showing details and addresses
     * URL: GET /user/{userId}/profile
     */
    @GetMapping("/{userId}/profile")
    public String profile(@PathVariable Long userId, Model model) {
        User user = userService.getUserById(userId);
        List<Address> addresses = userService.getAddresses(userId);
        model.addAttribute("user", user);
        model.addAttribute("addresses", addresses);
        return "user/profile";
    }

    /**
     * Register a new user
     * URL: POST /user/register
     */
    @PostMapping("/register")
    public String register(@RequestParam String name,
                            @RequestParam String email,
                            @RequestParam String phone,
                            RedirectAttributes redirectAttributes) {
        try {
            User user = userService.registerUser(name, email, phone);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Welcome, " + user.getName() + "! Account created successfully.");
            return "redirect:/user/" + user.getUserId() + "/profile";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/user/register";
        }
    }

    /**
     * Show register page
     * URL: GET /user/register
     */
    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        return "user/register";
    }

    /**
     * Add a new address for a user
     * URL: POST /user/{userId}/address/add
     */
    @PostMapping("/{userId}/address/add")
    public String addAddress(@PathVariable Long userId,
                              @RequestParam String street,
                              @RequestParam String city,
                              @RequestParam String pincode,
                              @RequestParam String label,
                              RedirectAttributes redirectAttributes) {
        try {
            userService.addAddress(userId, street, city, pincode, label);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Address added successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/user/" + userId + "/profile";
    }

    /**
     * Delete an address
     * URL: POST /user/{userId}/address/{addressId}/delete
     */
    @PostMapping("/{userId}/address/{addressId}/delete")
    public String deleteAddress(@PathVariable Long userId,
                                 @PathVariable Long addressId,
                                 RedirectAttributes redirectAttributes) {
        try {
            userService.deleteAddress(addressId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Address removed.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/user/" + userId + "/profile";
    }
    /**
 * Show login page
 * URL: GET /user/login
 */
@GetMapping("/login")
public String showLoginPage() {
    return "user/login";
}

/**
 * Process login
 * URL: POST /user/login
 */
@PostMapping("/login")
public String login(@RequestParam String email,
                    HttpSession session,
                    RedirectAttributes redirectAttributes) {
    try {
        User user = userService.login(email);
        session.setAttribute("loggedInUserId", user.getUserId());
        session.setAttribute("loggedInUserName", user.getName());
        redirectAttributes.addFlashAttribute("successMessage",
                "Welcome back, " + user.getName() + "!");
        return "redirect:/";
    } catch (Exception e) {
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        return "redirect:/user/login";
    }
}

/**
 * Logout - clears session and redirects to login page
 * URL: GET /user/logout
 */
@GetMapping("/logout")
public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
    session.invalidate();
    redirectAttributes.addFlashAttribute("successMessage", "You have been logged out.");
    return "redirect:/user/login";
}
}