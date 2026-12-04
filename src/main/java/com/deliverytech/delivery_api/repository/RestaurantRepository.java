package com.deliverytech.delivery_api.repository;

import com.deliverytech.delivery_api.model.Restaurant;

import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List; 
import java.util.Optional;
import java.math.BigDecimal;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    // Find by name
    Optional<Restaurant> findByName(String name);

    // Find by category
    List<Restaurant> findByCategory(String category);

    // Find active restaurants
    List<Restaurant> findByActiveTrue();

    // By delivery fee less than or equal
    List<Restaurant> findByDeliveryFeeLessThanEqual(BigDecimal fee);

    // Top 5 restaurants by name (alphabetical order)
    List<Restaurant> findTop5ByOrderByNameAsc();

    // Paginated (used in listRestaurants)
    Page<Restaurant> findByCategoryAndActive(String category, Boolean active, Pageable pageable);
    Page<Restaurant> findByCategory(String category, Pageable pageable);
    Page<Restaurant> findByActive(Boolean active, Pageable pageable);
    
    // Used in findRestaurantsByCategory
    List<Restaurant> findByCategoryAndActiveTrue(String category);

    // Custom query - restaurants with products
    @Query("SELECT DISTINCT r FROM Restaurant r JOIN r.products p WHERE r.active = true")
    List<Restaurant> findRestaurantsWithProducts();

    // Find by delivery fee range
    @Query("SELECT r FROM Restaurant r WHERE r.deliveryFee BETWEEN :min AND :max AND r.active = true")
    List<Restaurant> findByDeliveryFeeBetween(@Param("min") BigDecimal min, @Param("max") BigDecimal max);

    // Available categories
    @Query("SELECT DISTINCT r.category FROM Restaurant r WHERE r.active = true ORDER BY r.category")
    List<String> findAvailableCategories();

    /*
    @Query("SELECT r.name as restaurantName, " +
           "SUM(p.totalValue) as totalSales, " +
           "COUNT(p.id) as orderCount " +
           "FROM Restaurant r " +
           "LEFT JOIN Order p ON r.id = p.restaurant.id " +
           "GROUP BY r.id, r.name")
    List<SalesReport> salesReportByRestaurant();
    */
}
