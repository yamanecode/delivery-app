package com.deliverytech.delivery_api.service.impl;

import com.deliverytech.delivery_api.dto.req.ProductReqDTO;
import com.deliverytech.delivery_api.dto.res.ProductResDTO;
import com.deliverytech.delivery_api.model.Product;
import com.deliverytech.delivery_api.model.Restaurant;
import com.deliverytech.delivery_api.repository.ProductRepository;
import com.deliverytech.delivery_api.repository.RestaurantRepository;
import com.deliverytech.delivery_api.service.ProductService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CachePut;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Override
    /*
    We don't cache creations in general because, with the same key,
    the #id does not exist yet as a parameter.
    If you want, you can use @CachePut(value = "products", key = "#result.id")
    */
    public ProductResDTO registerProduct(ProductReqDTO dto) {
        // finding the restaurant by id and throwing an exception if it is not found
        Restaurant restaurant = restaurantRepository.findById(dto.getRestaurantId())
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found: " + dto.getRestaurantId()));

        Product product = toEntity(dto);
        product.setRestaurant(restaurant);
        product.setAvailable(true);

        Product saved = productRepository.save(product);
        return toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "#id")
    public ProductResDTO findProductById(Long id) {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        return toResponseDTO(product);
    }

    @Override
    @CachePut(value = "products", key = "#id") // Updates the cache with the new value
    public ProductResDTO updateProduct(Long id, ProductReqDTO dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));

        // if the restaurantId changed, link the product to the new restaurant
        if (!product.getRestaurant().getId().equals(dto.getRestaurantId())) {
            Restaurant newRestaurant = restaurantRepository.findById(dto.getRestaurantId())
                    .orElseThrow(() -> new IllegalArgumentException("Restaurant not found: " + dto.getRestaurantId()));
            product.setRestaurant(newRestaurant);
        }

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setCategory(dto.getCategory());

        Product updated = productRepository.save(product);
        return toResponseDTO(updated);
    }

    @Override
    public void removeProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));

        // TODO: if the product is linked to order items, check here and throw
        // a conflict (409) before removing, as documented in the controller
        productRepository.delete(product);
    }

    @Override
    @CachePut(value = "products", key = "#id")
    public ProductResDTO toggleAvailability(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));

        product.setAvailable(!product.isAvailable());

        Product saved = productRepository.save(product);
        return toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResDTO> findProductsByCategory(String category) {
        return productRepository.findByCategoryAndAvailableTrue(category)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResDTO> findProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResDTO> findProductsByRestaurant(Long restaurantId, Boolean available) {
        List<Product> products;

        if (available != null && available) {
            products = productRepository.findByRestaurantIdAndAvailable(restaurantId, true);
        } else if (available != null) {
            products = productRepository.findByRestaurantIdAndAvailable(restaurantId, available);
        } else {
            products = productRepository.findByRestaurantId(restaurantId);
        }

        return products.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // ---------- DTO <-> Entity conversions ----------

    private Product toEntity(ProductReqDTO dto) {
        Product product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setCategory(dto.getCategory());
        return product;
    }

    private ProductResDTO toResponseDTO(Product product) {
        ProductResDTO dto = new ProductResDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice() != null ? product.getPrice().doubleValue() : null);
        dto.setCategory(product.getCategory());
        dto.setAvailable(product.isAvailable());
        dto.setRestaurantId(product.getRestaurant().getId());
        return dto;
    }
}
