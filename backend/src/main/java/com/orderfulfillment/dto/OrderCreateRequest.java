package com.orderfulfillment.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

@Data
public class OrderCreateRequest {
    @NotNull
    private Long customerId;
    
    @NotEmpty
    private List<OrderItemRequest> items;
    
    @NotBlank
    private String shippingAddress;

    @Data
    public static class OrderItemRequest {
        @NotNull
        private Long productId;
        
        @NotNull
        private Integer quantity;
    }
}
