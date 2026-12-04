package com.deliverytech.delivery_api.dto.req;

import com.deliverytech.delivery_api.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

public class OrderStatusReqDTO {

    @NotNull(message = "Status is required")
    private OrderStatus status;

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    
}
