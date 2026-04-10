package com.kitchenkart.service;

import com.kitchenkart.gateway.PaymentGateway;
import com.kitchenkart.model.*;
import com.kitchenkart.repository.PaymentRepository;
import com.kitchenkart.repository.PaymentTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private PaymentTransactionRepository paymentTransactionRepository;

    @Autowired
    private OrderService orderService;

    @Autowired
    private PaymentGateway paymentGateway;

    @Transactional
    public Payment processPayment(Long orderId, PaymentMethod paymentMethod) {
        Order order = orderService.getOrderById(orderId);

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new IllegalStateException("Only CREATED orders can be paid.");
        }

        Optional<Payment> existingOpt = paymentRepository.findByOrderId(orderId);
        Payment payment;

        if (existingOpt.isPresent()) {
            payment = existingOpt.get();
            if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) {
                throw new IllegalStateException("Order #" + orderId + " is already paid.");
            }
            payment.setAmount(order.getTotalAmount());
            payment.setPaymentMethod(paymentMethod);
            payment.setGatewayName(paymentGateway.getGatewayName());
            payment.setPaymentStatus(PaymentStatus.INITIATED);
        } else {
            payment = new Payment(orderId, order.getTotalAmount(), paymentMethod, paymentGateway.getGatewayName());
        }

        payment = paymentRepository.save(payment);

        boolean success = paymentGateway.processPayment(payment);

        PaymentStatus txnStatus = success ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;
        String response = success
                ? "Payment approved by " + paymentGateway.getGatewayName()
                : "Payment failed in " + paymentGateway.getGatewayName();

        PaymentTransaction transaction = new PaymentTransaction(
                payment.getPaymentId(),
                "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                payment.getAmount(),
                txnStatus,
                response
        );
        paymentTransactionRepository.save(transaction);

        payment.setPaymentStatus(txnStatus);
        payment = paymentRepository.save(payment);

        if (success) {
            orderService.updateOrderStatus(orderId, OrderStatus.PAID);
        }

        return payment;
    }

    public Optional<Payment> getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    public List<PaymentTransaction> getTransactionsForOrder(Long orderId) {
        Optional<Payment> paymentOpt = paymentRepository.findByOrderId(orderId);
        if (paymentOpt.isEmpty()) {
            return Collections.emptyList();
        }
        return paymentTransactionRepository.findByPaymentIdOrderByTransactionTimeDesc(
                paymentOpt.get().getPaymentId()
        );
    }
}