package com.kitchenkart.gateway;

import com.kitchenkart.model.Payment;
import com.kitchenkart.model.PaymentMethod;
import org.springframework.stereotype.Component;

/**
 * Simulated gateway.
 * Demo behavior:
 * - UPI -> success
 * - CARD -> success
 * - NET_BANKING -> fail
 */
@Component
public class MockPaymentGateway implements PaymentGateway {

    @Override
    public boolean processPayment(Payment payment) {
        return payment.getPaymentMethod() != PaymentMethod.NET_BANKING;
    }

    @Override
    public boolean processRefund(Payment payment) {
        return true;
    }

    @Override
    public String getGatewayName() {
        return "MockGateway";
    }
}