package com.deliverytech.delivery_api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;


@Data
@Entity
public class Client {

    /*
    Using the @Id and @GeneratedValue(strategy = GenerationType.IDENTITY) annotations
    we define that the id field is the Primary Key (PK) of our
    Client table.
    */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private boolean active;

    /*
    TO-DO: add the date the Client was registered in the system
    private LocalDateTime registrationDate; 
    SEE UUIDV4, UUID V7, SNOWFLAKE...
    https://en.wikipedia.org/wiki/Universally_unique_identifier
    https://medium.com/@dinesharney/understanding-uuid-v4-uuid-v7-snowflake-id-and-nano-id-in-simple-terms-c50acf185b00
    */

    /*
    @JsonIgnore prevents a LazyInitializationException when serializing the Client to JSON,
    since "orders" is a Lazy collection and the Hibernate session is already closed
    when Jackson tries to serialize it (open-in-view=false)
    */
   @JsonIgnore
   @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
   private List<Order> orders;

}
