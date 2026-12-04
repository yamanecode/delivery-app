package com.deliverytech.delivery_api.dto.res;

import java.math.BigDecimal;

public class OrderCalculationResDTO {
 
    private BigDecimal totalValue;

    public OrderCalculationResDTO() {}

    public OrderCalculationResDTO(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }

    // Getters and Setters
    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }

}
