package com.orderfulfillment.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Data
public class CustomerDto {
    private Long id;
    
    @NotBlank
    private String name;
    
    @NotBlank
    private String email;
    
    private String phone;
    private String address;
    private LocalDateTime createdAt;
}
