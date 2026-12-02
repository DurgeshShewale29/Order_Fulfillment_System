package com.orderfulfillment.dto;

import jakarta.validation.constraints.Size;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;

@Data
public class InventoryAdjustmentDto {
    @NotNull
    private Integer delta;
    
    @Size(max = 255)
    private String reason;
}
