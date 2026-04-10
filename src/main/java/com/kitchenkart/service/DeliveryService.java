package com.kitchenkart.service;

import com.kitchenkart.model.Delivery;
import com.kitchenkart.model.DeliveryPartner;
import com.kitchenkart.model.DeliveryStatus;
import com.kitchenkart.repository.DeliveryPartnerRepository;
import com.kitchenkart.repository.DeliveryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeliveryService {

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private DeliveryPartnerRepository deliveryPartnerRepository;

    /**
     * Assigns an available delivery partner to an order.
     * Marks the partner as unavailable after assignment.
     */
    @Transactional
    public Delivery assignDelivery(Long orderId) {
        // Find an available partner
        List<DeliveryPartner> available = deliveryPartnerRepository.findByAvailableTrue();
        if (available.isEmpty()) {
            throw new RuntimeException("No delivery partners available right now.");
        }

        DeliveryPartner partner = available.get(0);
        partner.setAvailable(false);
        deliveryPartnerRepository.save(partner);

        Delivery delivery = new Delivery(orderId, partner);
        return deliveryRepository.save(delivery);
    }

    /**
     * Marks delivery as PICKED_UP with timestamp.
     */
    @Transactional
    public Delivery markPickedUp(Long deliveryId) {
        Delivery delivery = getDeliveryById(deliveryId);
        if (delivery.getStatus() != DeliveryStatus.ASSIGNED) {
            throw new IllegalStateException("Can only pick up an ASSIGNED delivery.");
        }
        delivery.setStatus(DeliveryStatus.PICKED_UP);
        delivery.setPickedUpAt(LocalDateTime.now());
        return deliveryRepository.save(delivery);
    }

    /**
     * Marks delivery as DELIVERED with timestamp.
     * Frees up the delivery partner again.
     */
    @Transactional
    public Delivery markDelivered(Long deliveryId) {
        Delivery delivery = getDeliveryById(deliveryId);
        if (delivery.getStatus() != DeliveryStatus.PICKED_UP) {
            throw new IllegalStateException("Can only deliver a PICKED_UP delivery.");
        }
        delivery.setStatus(DeliveryStatus.DELIVERED);
        delivery.setDeliveredAt(LocalDateTime.now());

        // Free up the partner
        DeliveryPartner partner = delivery.getDeliveryPartner();
        partner.setAvailable(true);
        deliveryPartnerRepository.save(partner);

        return deliveryRepository.save(delivery);
    }

    public Delivery getDeliveryById(Long deliveryId) {
        return deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new RuntimeException("Delivery not found: " + deliveryId));
    }

    public Delivery getDeliveryByOrderId(Long orderId) {
        return deliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("No delivery found for order: " + orderId));
    }

    public List<Delivery> getDeliveriesByPartner(Long partnerId) {
        return deliveryRepository.findByDeliveryPartner_PartnerId(partnerId);
    }

    public List<Delivery> getDeliveriesByStatus(DeliveryStatus status) {
        return deliveryRepository.findByStatus(status);
    }

    public List<DeliveryPartner> getAllPartners() {
        return deliveryPartnerRepository.findAll();
    }
}