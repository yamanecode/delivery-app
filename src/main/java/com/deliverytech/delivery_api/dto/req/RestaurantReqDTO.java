package com.deliverytech.delivery_api.dto.req;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

public class RestaurantReqDTO {

        /*
        Schemas are used in DTOs to describe fields;
        the example value shows the expected format.
        */
    @Schema(description = "Restaurant name",
            example = "Pizza Express")
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Schema(description = "Restaurant category",
            example = "Italiana",
            allowableValues = {"Italian", "Brazilian", "Japanese", "Mexican", "Arabic"})
    @NotBlank(message = "Category is required")
    private String category;

    @Schema(description = "Restaurant's full address",
            example = "123 Flower Street - Downtown")
    @NotBlank(message = "Address is required")
    @Size(max = 200, message = "Address must have at most 200 characters")
    private String address;

    @Schema(description = "Contact phone",
            example = "11999999999")
    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "\\d{10,11}", message = "Phone must have 10 or 11 digits")
    private String phone;

    @Schema(description = "Delivery fee in BRL",
            example = "5.50",
            minimum = "0")
    @NotNull(message = "Delivery fee is required")
    @DecimalMin(value = "0.0", message = "Delivery fee must be positive")
    private BigDecimal deliveryFee;

    @Schema(description = "Estimated delivery time in minutes",
            example = "45",
            minimum = "10",
            maximum = "120")
    @NotNull(message = "Delivery time is required")
    @Min(value = 10, message = "Minimum time is 10 minutes")
    @Max(value = 120, message = "Maximum time is 120 minutes")
    private Integer deliveryTime;

    @Schema(description = "Opening hours",
            example = "08:00-22:00")
    @NotBlank(message = "Opening hours are required")
    private String openingHours;

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public BigDecimal getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(BigDecimal deliveryFee) { this.deliveryFee = deliveryFee; }

    public Integer getDeliveryTime() { return deliveryTime; }
    public void setDeliveryTime(Integer deliveryTime) { this.deliveryTime = deliveryTime; }

    public String getOpeningHours() { return openingHours; }
    public void setOpeningHours(String openingHours) { this.openingHours = openingHours; }

}
