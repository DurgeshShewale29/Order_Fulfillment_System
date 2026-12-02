package com.orderfulfillment.dto;

import jakarta.validation.constraints.Size;

import lombok.Data;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class ProductDto {
    private Long id;
    
    @NotBlank
    @Size(max = 255)
    private String sku;
    
    @NotBlank
    @Size(max = 255)
    private String name;
    
    @Size(max = 255)
    private String description;
    
    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal price;
    
    @NotNull
    private Long categoryId;
    
    private String categoryName;
    
    private boolean active;
}
