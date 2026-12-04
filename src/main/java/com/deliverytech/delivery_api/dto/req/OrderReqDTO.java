package com.deliverytech.delivery_api.dto.req;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public class OrderReqDTO {

    @NotNull(message = "Client is required")
    private Long clientId;

    @NotNull(message = "Restaurant is required")
    private Long restaurantId;

    @NotBlank(message = "Delivery address is required")
    @Size(max = 200, message = "Address must have at most 200 characters")
    private String deliveryAddress;

    @NotEmpty(message = "Order must have at least one item")
    @Valid
    private List<OrderItemReqDTO> items;

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public List<OrderItemReqDTO> getItems() { return items; }
    public void setItems(List<OrderItemReqDTO> items) { this.items = items; }

}
