package com.deliverytech.delivery_api.dto.req;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class OrderCalculationReqDTO {

    @NotEmpty(message = "The item list cannot be empty")
    @Valid
    private List items;

    // Getters and Setters
    public List getItems() {
        return items;
    }

    public void setItems(List items) {
        this.items = items;
    }
}
