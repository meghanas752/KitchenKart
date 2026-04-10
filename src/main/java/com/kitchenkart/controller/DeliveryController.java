package com.kitchenkart.controller;

import com.kitchenkart.model.Delivery;
import com.kitchenkart.model.DeliveryPartner;
import com.kitchenkart.model.DeliveryStatus;
import com.kitchenkart.service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/delivery")
public class DeliveryController {

    @Autowired
    private DeliveryService deliveryService;

    /**
     * Delivery Partner Dashboard
     * Shows all deliveries and available partners
     * URL: GET /delivery/dashboard
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Delivery> assigned = deliveryService.getDeliveriesByStatus(DeliveryStatus.ASSIGNED);
        List<Delivery> pickedUp = deliveryService.getDeliveriesByStatus(DeliveryStatus.PICKED_UP);
        List<Delivery> delivered = deliveryService.getDeliveriesByStatus(DeliveryStatus.DELIVERED);
        List<DeliveryPartner> partners = deliveryService.getAllPartners();

        model.addAttribute("assigned", assigned);
        model.addAttribute("pickedUp", pickedUp);
        model.addAttribute("delivered", delivered);
        model.addAttribute("partners", partners);

        return "delivery/dashboard";
    }

    /**
     * Assign a delivery partner to an order
     * URL: POST /delivery/assign
     */
    @PostMapping("/assign")
    public String assignDelivery(@RequestParam Long orderId,
                                  RedirectAttributes redirectAttributes) {
        try {
            Delivery delivery = deliveryService.assignDelivery(orderId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Delivery assigned! Partner: " + delivery.getDeliveryPartner().getName());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/delivery/dashboard";
    }

    /**
     * Mark delivery as picked up
     * URL: POST /delivery/{id}/pickup
     */
    @PostMapping("/{id}/pickup")
    public String markPickedUp(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        try {
            deliveryService.markPickedUp(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Delivery #" + id + " marked as PICKED UP.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/delivery/dashboard";
    }

    /**
     * Mark delivery as delivered
     * URL: POST /delivery/{id}/delivered
     */
    @PostMapping("/{id}/delivered")
    public String markDelivered(@PathVariable Long id,
                                 RedirectAttributes redirectAttributes) {
        try {
            deliveryService.markDelivered(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Delivery #" + id + " marked as DELIVERED.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/delivery/dashboard";
    }
}