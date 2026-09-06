package com.orderfulfillment.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class WarehouseDto {
    private Long id;
    
    @NotBlank
    private String name;
    
    private String location;
}
