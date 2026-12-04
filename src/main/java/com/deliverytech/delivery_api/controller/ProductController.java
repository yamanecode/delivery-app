package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.service.ProductService;
import com.deliverytech.delivery_api.dto.req.*;
import com.deliverytech.delivery_api.dto.res.*;
import com.deliverytech.delivery_api.dto.ApiResponseWrapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
@Tag(name = "Products", description = "Product-related operations")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping
    @Operation(summary = "Register product",
               description = "Creates a new product in the system")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Product created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid data"),
        @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    public ResponseEntity<ApiResponseWrapper<ProductResDTO>> register(
            @Valid @RequestBody
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Data of the product to be created"
            ) ProductReqDTO dto) {

        ProductResDTO product = productService.registerProduct(dto);
        ApiResponseWrapper<ProductResDTO> response =
            new ApiResponseWrapper<>(true, product, "Product created successfully");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find product by ID",
               description = "Retrieves a specific product by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Product found"),
        @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ApiResponseWrapper<ProductResDTO>> findById(
            @Parameter(description = "Product ID")
            @PathVariable Long id) {

        ProductResDTO product = productService.findProductById(id);
        ApiResponseWrapper<ProductResDTO> response =
            new ApiResponseWrapper<>(true, product, "Product found");

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update product",
               description = "Updates the data of an existing product")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Product updated successfully"),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "400", description = "Invalid data")
    })
    public ResponseEntity<ApiResponseWrapper<ProductResDTO>> update(
            @Parameter(description = "Product ID")
            @PathVariable Long id,
            @Valid @RequestBody ProductReqDTO dto) {

        ProductResDTO product = productService.updateProduct(id, dto);
        ApiResponseWrapper<ProductResDTO> response =
            new ApiResponseWrapper<>(true, product, "Product updated successfully");

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove product",
               description = "Removes a product from the system")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Product removed successfully"),
        @ApiResponse(responseCode = "404", description = "Product not found"),
        @ApiResponse(responseCode = "409", description = "Product has associated orders")
    })
    public ResponseEntity<Void> remove(
            @Parameter(description = "Product ID")
            @PathVariable Long id) {

        productService.removeProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/availability")
    @Operation(summary = "Change availability",
               description = "Toggles the product's availability")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Availability changed successfully"),
        @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ApiResponseWrapper<ProductResDTO>> toggleAvailability(
            @Parameter(description = "Product ID")
            @PathVariable Long id) {

        ProductResDTO product = productService.toggleAvailability(id);
        ApiResponseWrapper<ProductResDTO> response =
            new ApiResponseWrapper<>(true, product, "Availability changed successfully");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Find by category",
               description = "Lists products of a specific category")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Products found")
    })
    public ResponseEntity<ApiResponseWrapper<List<ProductResDTO>>> findByCategory(
            @Parameter(description = "Product category")
            @PathVariable String category) {

        List<ProductResDTO> products = productService.findProductsByCategory(category);
        ApiResponseWrapper<List<ProductResDTO>> response =
            new ApiResponseWrapper<>(true, products, "Products found");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Find by name",
               description = "Searches products by name")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Search completed successfully")
    })
    public ResponseEntity<ApiResponseWrapper<List<ProductResDTO>>> findByName(
            @Parameter(description = "Product name")
            @RequestParam String name) {

        List<ProductResDTO> products = productService.findProductsByName(name);
        ApiResponseWrapper<List<ProductResDTO>> response =
            new ApiResponseWrapper<>(true, products, "Search completed successfully");

        return ResponseEntity.ok(response);
    }
}
