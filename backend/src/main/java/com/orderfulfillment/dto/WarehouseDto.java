package com.orderfulfillment.dto;

import jakarta.validation.constraints.Size;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class WarehouseDto {
    private Long id;
    
    @NotBlank
    @Size(max = 255)
    private String name;
    
    @Size(max = 255)
    private String location;
}
