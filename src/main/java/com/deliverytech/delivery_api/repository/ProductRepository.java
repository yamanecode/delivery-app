package com.deliverytech.delivery_api.repository;

import com.deliverytech.delivery_api.model.Product;

import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List; 
import java.math.BigDecimal;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Products by restaurant
    List<Product> findByRestaurantId(Long restaurantId);

    // Only available products
    List<Product> findByAvailableTrue();

    // Products by category
    List<Product> findByCategory(String category);

    // By price (less than or equal)
    List<Product> findByPriceLessThanEqual(BigDecimal price);

    // Find by price range
    List<Product> findByPriceBetweenAndAvailableTrue(BigDecimal minPrice, BigDecimal maxPrice);

    // Find products cheaper than a value
    List<Product> findByPriceLessThanEqualAndAvailableTrue(BigDecimal price);

    // Order by price
    List<Product> findByAvailableTrueOrderByPriceAsc();
    List<Product> findByAvailableTrueOrderByPriceDesc();

    List<Product> findByCategoryAndAvailableTrue(String category);

    List<Product> findByNameContainingIgnoreCase(String name);
    
    List<Product> findByRestaurantIdAndAvailable(Long restaurantId, Boolean available);

    // Custom query - best-selling products
    @Query("""
        SELECT ip.product 
        FROM OrderItem ip 
        GROUP BY ip.product 
        ORDER BY COUNT(ip) DESC
    """)
    List<Product> findBestSellingProducts();

    // Custom query - products by restaurant and category
    @Query("SELECT p FROM Product p WHERE p.restaurant.id = :restaurantId " +
           "AND p.category = :category AND p.available = true")
    List<Product> findByRestaurantAndCategory(@Param("restaurantId") Long restaurantId,
                                                @Param("category") String category);

    // Count products by restaurant
    @Query("SELECT COUNT(p) FROM Product p WHERE p.restaurant.id = :restaurantId")
    long countByRestaurantId(@Param("restaurantId") Long restaurantId);

    @Query(value = "SELECT c.name, COUNT(p.id) as total_orders " +
               "FROM client c " +
               "LEFT JOIN orders p ON c.id = p.client_id " +
               "GROUP BY c.id, c.name " +
               "ORDER BY total_orders DESC " +
               "LIMIT 10", nativeQuery = true)
    List<Object[]> rankClientsByOrders();
}

