package com.deliverytech.delivery_api.service.impl;

import com.deliverytech.delivery_api.dto.req.RestaurantReqDTO;
import com.deliverytech.delivery_api.dto.res.RestaurantResDTO;
import com.deliverytech.delivery_api.model.Restaurant;
import com.deliverytech.delivery_api.repository.RestaurantRepository;
import com.deliverytech.delivery_api.service.RestaurantService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RestaurantServiceImpl implements RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Override
    public RestaurantResDTO register(RestaurantReqDTO dto) {
        // validation: unique name
        if (restaurantRepository.findByName(dto.getName()).isPresent()) {
            throw new IllegalArgumentException("Restaurant already registered: " + dto.getName());
        }

        Restaurant restaurant = toEntity(dto);
        restaurant.setActive(true);

        Restaurant saved = restaurantRepository.save(restaurant);
        return toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RestaurantResDTO> listRestaurants(String category, Boolean active, Pageable pageable) {
        Page<Restaurant> page;

        if (category != null && active != null) {
            page = restaurantRepository.findByCategoryAndActive(category, active, pageable);
        } else if (category != null) {
            page = restaurantRepository.findByCategory(category, pageable);
        } else if (active != null) {
            page = restaurantRepository.findByActive(active, pageable);
        } else {
            page = restaurantRepository.findAll(pageable);
        }

        return page.map(this::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public RestaurantResDTO findRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found: " + id));
        return toResponseDTO(restaurant);
    }

    @Override
    public RestaurantResDTO updateRestaurant(Long id, RestaurantReqDTO dto) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found: " + id));

        // checks whether the name changed and if another restaurant already has the new name
        if (!restaurant.getName().equals(dto.getName()) &&
                restaurantRepository.findByName(dto.getName()).isPresent()) {
            throw new IllegalArgumentException("Name already registered: " + dto.getName());
        }

        restaurant.setName(dto.getName());
        restaurant.setCategory(dto.getCategory());
        restaurant.setAddress(dto.getAddress());
        restaurant.setPhone(dto.getPhone());
        restaurant.setDeliveryFee(dto.getDeliveryFee());
        restaurant.setDeliveryTime(dto.getDeliveryTime());
        restaurant.setOpeningHours(dto.getOpeningHours());

        Restaurant updated = restaurantRepository.save(restaurant);
        return toResponseDTO(updated);
    }

    @Override
    public RestaurantResDTO changeRestaurantStatus(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found: " + id));

        restaurant.setActive(!restaurant.isActive());

        Restaurant saved = restaurantRepository.save(restaurant);
        return toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RestaurantResDTO> findRestaurantsByCategory(String category) {
        return restaurantRepository.findByCategoryAndActiveTrue(category)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateDeliveryFee(Long id, String cep) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found: " + id));

        // TODO: replace with a real calculation based on distance/ZIP code
        return restaurant.getDeliveryFee();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RestaurantResDTO> findNearbyRestaurants(String cep, Integer radius) {
        // TODO: replace with real geolocation logic
        return restaurantRepository.findByActiveTrue()
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // ---------- DTO <-> Entity conversions ----------

    private Restaurant toEntity(RestaurantReqDTO dto) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(dto.getName());
        restaurant.setCategory(dto.getCategory());
        restaurant.setAddress(dto.getAddress());
        restaurant.setPhone(dto.getPhone());
        restaurant.setDeliveryFee(dto.getDeliveryFee());
        restaurant.setDeliveryTime(dto.getDeliveryTime());
        restaurant.setOpeningHours(dto.getOpeningHours());
        return restaurant;
    }

    private RestaurantResDTO toResponseDTO(Restaurant restaurant) {
        RestaurantResDTO dto = new RestaurantResDTO();
        dto.setId(restaurant.getId());
        dto.setName(restaurant.getName());
        dto.setCategory(restaurant.getCategory());
        dto.setAddress(restaurant.getAddress());
        dto.setPhone(restaurant.getPhone());
        dto.setDeliveryFee(restaurant.getDeliveryFee());
        dto.setDeliveryTime(restaurant.getDeliveryTime());
        dto.setOpeningHours(restaurant.getOpeningHours());
        dto.setActive(restaurant.isActive());
        return dto;
    }
}
