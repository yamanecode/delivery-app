package com.deliverytech.delivery_api.service;

import com.deliverytech.delivery_api.dto.req.ProductReqDTO;
import com.deliverytech.delivery_api.dto.res.ProductResDTO;

import java.util.List;

/*
 Contract for the Product service layer.
 The implementation is in service.impl.ProductServiceImpl
*/
public interface ProductService {

    // Registers a new product linked to a restaurant
    ProductResDTO registerProduct(ProductReqDTO dto);

    // Finds a product by id, throwing an exception if it does not exist
    ProductResDTO findProductById(Long id);

    // Updates the data of an existing product
    ProductResDTO updateProduct(Long id, ProductReqDTO dto);

    // Removes a product from the system
    void removeProduct(Long id);

    // Toggles the product's availability
    ProductResDTO toggleAvailability(Long id);

    // Finds available products by category
    List<ProductResDTO> findProductsByCategory(String category);

    // Finds products by name (partial search)
    List<ProductResDTO> findProductsByName(String name);

    // Lists a restaurant's products, optionally filtering by availability
    List<ProductResDTO> findProductsByRestaurant(Long restaurantId, Boolean available);

}
