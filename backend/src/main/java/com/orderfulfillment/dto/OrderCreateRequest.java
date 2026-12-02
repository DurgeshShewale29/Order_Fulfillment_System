package com.orderfulfillment.dto;

import jakarta.validation.constraints.Size;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.util.List;

@Data
public class OrderCreateRequest {
    @NotNull
    private Long customerId;
    
    @NotEmpty
    @Valid
    private List<OrderItemRequest> items;
    
    @NotBlank
    @Size(max = 255)
    private String shippingAddress;

    @Data
    public static class OrderItemRequest {
        @NotNull
        private Long productId;
        
        @NotNull
        @Positive
        private Integer quantity;
    }
}
