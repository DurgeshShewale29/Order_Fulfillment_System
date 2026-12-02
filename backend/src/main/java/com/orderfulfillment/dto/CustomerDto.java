package com.orderfulfillment.dto;

import jakarta.validation.constraints.Size;

import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Data
public class CustomerDto {
    private Long id;
    
    @NotBlank
    @Size(max = 255)
    private String name;
    
    @NotBlank
    @Email
    @Size(max = 255)
    private String email;
    
    @Size(max = 255)
    private String phone;
    @Size(max = 255)
    private String address;
    private LocalDateTime createdAt;
}
