package com.orderfulfillment.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ShipmentDto {
    private Long id;
    private Long orderId;
    private String carrier;
    private String trackingNumber;
    private LocalDateTime shippedDate;
    private LocalDateTime deliveryDate;
    private String shipmentStatus;
}
