package com.kitchenkart.gateway;

import com.kitchenkart.model.Payment;

public interface PaymentGateway {
    boolean processPayment(Payment payment);
    boolean processRefund(Payment payment);
    String getGatewayName();
}