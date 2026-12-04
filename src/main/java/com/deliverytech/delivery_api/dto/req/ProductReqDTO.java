package com.deliverytech.delivery_api.dto.req;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;


@Data
public class ProductReqDTO {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    private String name;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    @DecimalMax(value = "500.00", message = "Price cannot exceed R$ 500.00")
    private BigDecimal price;

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 500, message = "Description must be between 10 and 500 characters")
    private String description;

    @NotNull(message = "Restaurant ID is required")
    @Positive(message = "Restaurant ID must be positive")
    private Long restaurantId;

    @Pattern(regexp = "^(https?://).*\\.(jpg|jpeg|png|gif)$",
             message = "Image URL must be valid and in JPG, JPEG, PNG or GIF format")
    private String imageUrl;

    @AssertTrue(message = "Product must be available by default")
    private Boolean available = true;

}
