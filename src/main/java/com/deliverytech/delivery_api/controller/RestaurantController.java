package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.service.ProductService;
import com.deliverytech.delivery_api.service.RestaurantService;

import com.deliverytech.delivery_api.dto.req.*;
import com.deliverytech.delivery_api.dto.res.*;
import com.deliverytech.delivery_api.dto.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@CrossOrigin(origins = "*")
/*
The @Tag annotation groups the endpoints;
its name and description options set the group's name and description
*/
@Tag(name = "Restaurants", description = "Restaurant-related operations")
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    @Autowired
    private ProductService productService;

    @PostMapping
    @Operation(summary = "Register restaurant",
               description = "Creates a new restaurant in the system")

    /*
    The @ApiResponse annotation documents the HTTP statuses
    that an endpoint can return;
    responseCode is the HTTP status the endpoint
    or method will respond with.
    */
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Restaurant created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid data"),
        @ApiResponse(responseCode = "409", description = "Restaurant already exists")
    })
    public ResponseEntity<ApiResponseWrapper<RestaurantResDTO>> register(
            @Valid @RequestBody
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Data of the restaurant to be created"
            ) RestaurantReqDTO dto) {

        RestaurantResDTO restaurant = restaurantService.register(dto);
        ApiResponseWrapper<RestaurantResDTO> response =
            new ApiResponseWrapper<>(true, restaurant, "Restaurant created successfully");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List restaurants",
               description = "Lists restaurants with optional filters and pagination")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List retrieved successfully")
    })
    public ResponseEntity<PagedResponseWrapper<RestaurantResDTO>> list(
            @Parameter(description = "Restaurant category")
            @RequestParam(required = false) String category,
            @Parameter(description = "Restaurant active status")
            @RequestParam(required = false) Boolean active,
            @Parameter(description = "Pagination parameters")
            Pageable pageable) {

        Page<RestaurantResDTO> restaurants =
            restaurantService.listRestaurants(category, active, pageable);

        PagedResponseWrapper<RestaurantResDTO> response =
            new PagedResponseWrapper<>(restaurants);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find restaurant by ID",
               description = "Retrieves a specific restaurant by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Restaurant found"),
        @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    public ResponseEntity<ApiResponseWrapper<RestaurantResDTO>> findById(
            @Parameter(description = "Restaurant ID")
            @PathVariable Long id) {

        RestaurantResDTO restaurant = restaurantService.findRestaurantById(id);
        ApiResponseWrapper<RestaurantResDTO> response =
            new ApiResponseWrapper<>(true, restaurant, "Restaurant found");

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update restaurant",
               description = "Updates the data of an existing restaurant")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Restaurant updated successfully"),
        @ApiResponse(responseCode = "404", description = "Restaurant not found"),
        @ApiResponse(responseCode = "400", description = "Invalid data")
    })
    public ResponseEntity<ApiResponseWrapper<RestaurantResDTO>> update(
            @Parameter(description = "Restaurant ID")
            @PathVariable Long id,
            @Valid @RequestBody RestaurantReqDTO dto) {

        RestaurantResDTO restaurant = restaurantService.updateRestaurant(id, dto);
        ApiResponseWrapper<RestaurantResDTO> response =
            new ApiResponseWrapper<>(true, restaurant, "Restaurant updated successfully");

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Activate/Deactivate restaurant",
               description = "Toggles the restaurant's active/inactive status")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Status changed successfully"),
        @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    public ResponseEntity<ApiResponseWrapper<RestaurantResDTO>> changeStatus(
            @Parameter(description = "Restaurant ID")
            @PathVariable Long id) {

        RestaurantResDTO restaurant = restaurantService.changeRestaurantStatus(id);
        ApiResponseWrapper<RestaurantResDTO> response =
            new ApiResponseWrapper<>(true, restaurant, "Status changed successfully");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Find by category",
               description = "Lists restaurants of a specific category")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Restaurants found")
    })
    public ResponseEntity<ApiResponseWrapper<List<RestaurantResDTO>>> findByCategory(
            @Parameter(description = "Restaurant category")
            @PathVariable String category) {

        List<RestaurantResDTO> restaurants =
            restaurantService.findRestaurantsByCategory(category);

        ApiResponseWrapper<List<RestaurantResDTO>> response =
            new ApiResponseWrapper<>(true, restaurants, "Restaurants found");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/delivery-fee/{cep}")
    @Operation(summary = "Calculate delivery fee",
               description = "Calculates the delivery fee for a specific ZIP code (CEP)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Fee calculated successfully"),
        @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    public ResponseEntity<ApiResponseWrapper<BigDecimal>> calculateDeliveryFee(
            @Parameter(description = "Restaurant ID")
            @PathVariable Long id,
            @Parameter(description = "Destination ZIP code (CEP)")
            @PathVariable String cep) {

        BigDecimal fee = restaurantService.calculateDeliveryFee(id, cep);
        ApiResponseWrapper<BigDecimal> response =
            new ApiResponseWrapper<>(true, fee, "Fee calculated successfully");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/nearby/{cep}")
    @Operation(summary = "Nearby restaurants",
               description = "Lists restaurants near a ZIP code (CEP)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Nearby restaurants found")
    })
    public ResponseEntity<ApiResponseWrapper<List<RestaurantResDTO>>> findNearby(
            @Parameter(description = "Reference ZIP code (CEP)")
            @PathVariable String cep,
            @Parameter(description = "Radius in km")
            @RequestParam(defaultValue = "10") Integer radius) {

        List<RestaurantResDTO> restaurants =
            restaurantService.findNearbyRestaurants(cep, radius);

        ApiResponseWrapper<List<RestaurantResDTO>> response =
            new ApiResponseWrapper<>(true, restaurants, "Nearby restaurants found");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{restaurantId}/products")
    @Operation(summary = "Restaurant products",
               description = "Lists all products of a restaurant")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Products found"),
        @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    public ResponseEntity<ApiResponseWrapper<List<ProductResDTO>>> findRestaurantProducts(
            @Parameter(description = "Restaurant ID")
            @PathVariable Long restaurantId,
            @Parameter(description = "Filter available only")
            @RequestParam(required = false) Boolean available) {

        List<ProductResDTO> products =
            productService.findProductsByRestaurant(restaurantId, available);

        ApiResponseWrapper<List<ProductResDTO>> response =
            new ApiResponseWrapper<>(true, products, "Products found");

        return ResponseEntity.ok(response);
    }
}