package com.deliverytech.delivery_api.service;

import com.deliverytech.delivery_api.dto.req.RestaurantReqDTO;
import com.deliverytech.delivery_api.dto.res.RestaurantResDTO;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

/*
 Contract for the Restaurant service layer.
 The implementation is in service.impl.RestaurantServiceImpl
*/
public interface RestaurantService {

    // Registers a new restaurant from the received DTO
    RestaurantResDTO register(RestaurantReqDTO dto);

    // Lists restaurants with optional filters (category/active) and pagination
    Page<RestaurantResDTO> listRestaurants(String category, Boolean active, Pageable pageable);

    // Finds a restaurant by id, throwing an exception if it does not exist
    RestaurantResDTO findRestaurantById(Long id);

    // Updates the data of an existing restaurant
    RestaurantResDTO updateRestaurant(Long id, RestaurantReqDTO dto);

    // Toggles the restaurant's active/inactive status
    RestaurantResDTO changeRestaurantStatus(Long id);

    // Finds active restaurants by category
    List<RestaurantResDTO> findRestaurantsByCategory(String category);

    // Calculates a restaurant's delivery fee for a specific ZIP code (CEP)
    BigDecimal calculateDeliveryFee(Long id, String cep);

    // Finds restaurants near a ZIP code (CEP) within a radius (km)
    List<RestaurantResDTO> findNearbyRestaurants(String cep, Integer radius);

}