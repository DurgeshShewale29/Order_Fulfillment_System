package com.orderfulfillment.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;

@Data
public class InventoryAdjustmentDto {
    @NotNull
    private Integer delta;
    
    private String reason;
}
