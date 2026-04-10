package com.kitchenkart.service;

import com.kitchenkart.gateway.PaymentGateway;
import com.kitchenkart.model.*;
import com.kitchenkart.repository.PaymentRepository;
import com.kitchenkart.repository.RefundRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class RefundService {

    @Autowired
    private RefundRepository refundRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderService orderService;

    @Autowired
    private PaymentGateway paymentGateway;

    @Transactional
    public Refund processRefund(Long orderId, String reason) {
        Order order = orderService.getOrderById(orderId);

        if (order.getStatus() != OrderStatus.CANCELLED) {
            throw new IllegalStateException("Refund can be processed only for CANCELLED orders.");
        }

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalStateException("No payment record found for order #" + orderId));

        if (payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
            throw new IllegalStateException("Refund allowed only for successful payments.");
        }

        Optional<Refund> existingRefundOpt = refundRepository.findByOrderId(orderId);
        if (existingRefundOpt.isPresent() &&
                existingRefundOpt.get().getRefundStatus() == RefundStatus.SUCCESS) {
            throw new IllegalStateException("Refund already completed for order #" + orderId);
        }

        Refund refund = existingRefundOpt.orElse(
                new Refund(orderId, payment.getPaymentId(), payment.getAmount(), reason)
        );

        refund.setAmount(payment.getAmount());
        refund.setReason(reason);
        refund.setRefundStatus(RefundStatus.INITIATED);
        refund = refundRepository.save(refund);

        boolean success = paymentGateway.processRefund(payment);

        refund.setRefundRef("RFND-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        refund.setRefundStatus(success ? RefundStatus.SUCCESS : RefundStatus.FAILED);
        refund = refundRepository.save(refund);

        if (success) {
            orderService.updateOrderStatus(orderId, OrderStatus.REFUNDED);
        }

        return refund;
    }

    public Optional<Refund> getRefundByOrderId(Long orderId) {
        return refundRepository.findByOrderId(orderId);
    }
}