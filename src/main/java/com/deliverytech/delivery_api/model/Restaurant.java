package com.deliverytech.delivery_api.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Data
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String category;
    private String address;
    private String phone;
    private BigDecimal deliveryFee;
    private Integer deliveryTime;
    private String openingHours;
    private boolean active;
    private BigDecimal rating;

    /* Registration date and time of the restaurant, filled in automatically */
    @Column
    private LocalDateTime registrationDate;

    // Relationships with Order and Product,
    // handled with @JsonIgnore to avoid serialization problems
    @JsonIgnore
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL)
    private List<Order> orders;

    @JsonIgnore
    @OneToMany(mappedBy = "restaurant")
    private List<Product> products;

    // Automatically sets the registration date before persisting
    @PrePersist
    protected void onPrePersist() {
        this.registrationDate = LocalDateTime.now();
    }

}
