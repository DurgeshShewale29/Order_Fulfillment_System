package com.orderfulfillment.dto;

import jakarta.validation.constraints.Size;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class CategoryDto {
    private Long id;
    
    @NotBlank
    @Size(max = 255)
    private String name;
    
    @Size(max = 255)
    private String description;
}
