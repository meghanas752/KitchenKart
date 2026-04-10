
package com.kitchenkart.controller;

import com.kitchenkart.model.*;
import com.kitchenkart.service.CartService;
import com.kitchenkart.service.OrderService;
import com.kitchenkart.service.PaymentService;
import com.kitchenkart.service.RefundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CartService cartService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private RefundService refundService;

    @GetMapping("/{customerId}")
    public String orderHistory(@PathVariable Long customerId, Model model) {
        List<Order> orders = orderService.getOrderHistory(customerId);
        model.addAttribute("orders", orders);
        model.addAttribute("customerId", customerId);
        return "orders/history";
    }

    @GetMapping("/detail/{orderId}")
    public String orderDetail(@PathVariable Long orderId, Model model) {
        Order order = orderService.getOrderById(orderId);

        Optional<Payment> paymentOpt = paymentService.getPaymentByOrderId(orderId);
        Optional<Refund> refundOpt = refundService.getRefundByOrderId(orderId);

        model.addAttribute("order", order);
        model.addAttribute("orderStatuses", OrderStatus.values());
        model.addAttribute("payment", paymentOpt.orElse(null));
        model.addAttribute("transactions", paymentService.getTransactionsForOrder(orderId));
        model.addAttribute("refund", refundOpt.orElse(null));

        return "orders/detail";
    }

    @PostMapping("/create")
    public String createOrder(@RequestParam Long customerId,
                              RedirectAttributes redirectAttributes) {
        try {
            Order order = cartService.checkout(customerId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Order #" + order.getOrderId() + " placed! Please complete payment.");
            return "redirect:/orders/" + order.getOrderId() + "/pay";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/cart/" + customerId;
        }
    }

    @GetMapping("/{orderId}/pay")
    public String showPaymentPage(@PathVariable Long orderId,
                                  RedirectAttributes redirectAttributes,
                                  Model model) {
        Order order = orderService.getOrderById(orderId);

        if (order.getStatus() != OrderStatus.CREATED) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Order #" + orderId + " is not awaiting payment (current status: " + order.getStatus() + ").");
            return "redirect:/orders/detail/" + orderId;
        }

        model.addAttribute("order", order);
        model.addAttribute("paymentMethods", PaymentMethod.values());
        return "orders/payment";
    }

    @PostMapping("/{orderId}/pay")
    public String processPayment(@PathVariable Long orderId,
                                 @RequestParam PaymentMethod paymentMethod,
                                 RedirectAttributes redirectAttributes) {
        try {
            Payment payment = paymentService.processPayment(orderId, paymentMethod);

            if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) {
                redirectAttributes.addFlashAttribute("successMessage",
                        "Payment successful! Order #" + orderId + " is confirmed.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Payment failed for Order #" + orderId + ". Please try again.");
                return "redirect:/orders/" + orderId + "/pay";
            }
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/orders/" + orderId + "/pay";
        }

        return "redirect:/orders/detail/" + orderId;
    }

    @PostMapping("/{orderId}/cancel")
    public String cancelOrder(@PathVariable Long orderId,
                              @RequestParam String reason,
                              RedirectAttributes redirectAttributes) {
        try {
            Order orderBeforeCancel = orderService.getOrderById(orderId);
            boolean paidOrder = orderBeforeCancel.getStatus() == OrderStatus.PAID;

            orderService.cancelOrder(orderId, reason);

            if (paidOrder) {
                Refund refund = refundService.processRefund(orderId, reason);
                if (refund.getRefundStatus() == RefundStatus.SUCCESS) {
                    redirectAttributes.addFlashAttribute("successMessage",
                            "Order #" + orderId + " cancelled and refund processed successfully.");
                } else {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "Order cancelled, but refund failed.");
                }
            } else {
                redirectAttributes.addFlashAttribute("successMessage",
                        "Order #" + orderId + " has been cancelled successfully.");
            }
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/orders/detail/" + orderId;
    }

    @PostMapping("/{orderId}/status")
    public String updateStatus(@PathVariable Long orderId,
                               @RequestParam OrderStatus newStatus,
                               RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderStatus(orderId, newStatus);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Order status updated to: " + newStatus);
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/orders/detail/" + orderId;
    }

    @GetMapping("/status/{status}")
    public String ordersByStatus(@PathVariable OrderStatus status, Model model) {
        List<Order> orders = orderService.getOrdersByStatus(status);
        model.addAttribute("orders", orders);
        model.addAttribute("filterStatus", status);
        return "orders/history";
    }
}
