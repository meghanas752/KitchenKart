package com.kitchenkart.model;

import jakarta.persistence.*;

@Entity
@Table(name = "addresses")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long addressId;

    private String street;
    private String city;
    private String pincode;
    private String label; // e.g. "Home", "Work"

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public Address() {}

    public Address(String street, String city, String pincode, String label, User user) {
        this.street = street;
        this.city = city;
        this.pincode = pincode;
        this.label = label;
        this.user = user;
    }

    public Long getAddressId() { return addressId; }
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}