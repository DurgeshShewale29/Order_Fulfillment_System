package com.orderfulfillment.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class ProductDto {
    private Long id;
    
    @NotBlank
    private String sku;
    
    @NotBlank
    private String name;
    
    private String description;
    
    @NotNull
    private BigDecimal price;
    
    @NotNull
    private Long categoryId;
    
    private String categoryName;
    
    private boolean active;
}
