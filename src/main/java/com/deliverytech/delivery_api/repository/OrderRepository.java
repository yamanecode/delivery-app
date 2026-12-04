package com.deliverytech.delivery_api.repository;

import com.deliverytech.delivery_api.model.Client;
import com.deliverytech.delivery_api.model.Order;

import com.deliverytech.delivery_api.enums.OrderStatus;

import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List; 
import java.util.Optional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/* The annotation is not required because Spring Data JPA already understands
automatically that @Repository is not needed here

The difference between using the annotation or not is semantic clarity:
one is explicit, the other is implicit (by the name/extension),
but it is not required

*/
public interface OrderRepository extends JpaRepository<Order, Long> {


    // Find orders by client
    List<Order> findByClientOrderByOrderDateDesc(Client client);

    // Find orders by client ID
    List<Order> findByClientIdOrderByOrderDateDesc(Long clientId);

    /*
    Find orders by client ID, fetching the items too (fetch join).
    We use DISTINCT because a JOIN FETCH on a collection can produce
    repeated rows for the same order (one per item), and DISTINCT
    removes those duplicates from the final result.
    */
    @Query("SELECT DISTINCT p FROM Order p LEFT JOIN FETCH p.items " +
           "WHERE p.client.id = :clientId ORDER BY p.orderDate DESC")
    List<Order> findByClientIdWithItems(@Param("clientId") Long clientId);

    // Find by status
    List<Order> findByOrderStatusOrderByOrderDateDesc(OrderStatus orderStatus);


    // Find by order number
    Order findByOrderNumber(String orderNumber);

    /*
    Find order by ID, fetching the items too (fetch join).
    This avoids a LazyInitializationException when serializing the order to JSON,
    since the "items" collection is loaded by the query itself,
    still inside the transaction.
    */
    @Query("SELECT p FROM Order p LEFT JOIN FETCH p.items WHERE p.id = :id")
    Optional<Order> findByIdWithItems(@Param("id") Long id);

    // Find orders within a date range
    List<Order> findByOrderDateBetweenOrderByOrderDateDesc(LocalDateTime start, LocalDateTime end);

    // Find orders by restaurant
    @Query("SELECT p FROM Order p WHERE p.restaurant.id = :restaurantId ORDER BY p.orderDate DESC")
    List<Order> findByRestaurantId(@Param("restaurantId") Long restaurantId);

    // Report - orders by status
    @Query("SELECT p.orderStatus, COUNT(p) FROM Order p GROUP BY p.orderStatus")
    List<Object[]> countOrdersByStatus();

    // Pending orders (for the dashboard)
    @Query("SELECT p FROM Order p WHERE p.orderStatus IN ('PENDING', 'CONFIRMED', 'PREPARING') " +
           "ORDER BY p.orderDate ASC")
    List<Order> findPendingOrders();

    // FIX: find orders of a specific day using the given parameters
    @Query("SELECT p FROM Order p WHERE p.orderDate >= :startOfDay AND p.orderDate <= :endOfDay ORDER BY p.orderDate DESC")
    List<Order> findTodayOrders(
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay);

}