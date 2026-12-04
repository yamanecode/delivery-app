package com.deliverytech.delivery_api.model;

import com.deliverytech.delivery_api.enums.OrderStatus;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


@Data
@Entity
@Table(name = "orders")
public class Order {

    /*
    Using the @Id and @GeneratedValue(strategy = GenerationType.IDENTITY) annotations
    we define that the id field is the Primary Key (PK) of our
    Order table.
    */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String orderNumber;
    private LocalDateTime orderDate;
    private Boolean delivery;
    private BigDecimal subtotal;
    private BigDecimal deliveryFee;
    private BigDecimal totalValue;

    // TO-DO: add an order notes field

    /*
    implement a payment method field
    (ENUM: CASH, CREDIT_CARD, DEBIT_CARD, PIX, OTHER)
    */

    // to store the enum name in the database, we use @Enumerated(EnumType.STRING)
    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus;

    // Address provided by the client when placing the order (OrderReqDTO.deliveryAddress)
    @Column(length = 200)
    private String deliveryAddress;

    // Relationship with Client
    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    // Relationship with OrderItem
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> items;

    // Relationship with Restaurant
    @ManyToOne
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;


}
