package com.deliverytech.delivery_api.repository;

import com.deliverytech.delivery_api.enums.OrderStatus;
import com.deliverytech.delivery_api.model.Client;

import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List; 
import java.util.Optional;

public interface ClientRepository  extends JpaRepository<Client, Long> {

    // find client by email
    Optional<Client> findByEmail(String email);

    // find active clients
    List<Client> findByActiveTrue();

    // find client by email only if active
    boolean existsByEmailAndActiveTrue(String email);

    // Search by name (partial, case-insensitive)
    List<Client> findByNameContainingIgnoreCase(String name);

    // Check whether the email already exists
    boolean existsByEmail(String email);

    // custom query: clients with orders in a given status
    @Query("SELECT c FROM Client c JOIN c.orders p WHERE p.orderStatus = :status")
    List<Client> findClientsWithActiveOrders(@Param("status") OrderStatus status);

    // Custom JPQL query to find clients by address
    @Query("SELECT c FROM Client c WHERE c.address LIKE %:address")
    List<Client> findClientsByAddress(@Param("address") String address);

    // Custom query to count clients
    @Query("SELECT COUNT(c) FROM Client c")
    long countClients();

}
