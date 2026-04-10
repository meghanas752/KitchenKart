package com.kitchenkart.model;

import jakarta.persistence.*;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "delivery_partners")
public class DeliveryPartner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long partnerId;

    private String name;
    private String phone;
    private boolean available;

    @OneToMany(mappedBy = "deliveryPartner", cascade = CascadeType.ALL)
    private List<Delivery> deliveries = new ArrayList<>();

    public DeliveryPartner() {}

    public DeliveryPartner(String name, String phone) {
        this.name = name;
        this.phone = phone;
        this.available = true;
    }

    public Long getPartnerId() { return partnerId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public List<Delivery> getDeliveries() { return deliveries; }
}