package com.deliverytech.delivery_api.dto.req;

import jakarta.validation.constraints.*;

public class OrderItemReqDTO {

    /*
    @NotNull annotation so the field does not accept null values.
    Null is not the same as empty
    */
    @NotNull(message = "Product is required")
    private Long productId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Max(value = 10, message = "Maximum quantity is 10")
    private Integer quantity;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

}
