package com.city.delivery.dto.request;

import lombok.Data;

@Data
public class CreateOrderRequest {
    
    private Long sourceBuildingId;
    private Long targetBuildingId;
    private Long warehouseId;
    private String deliveryType;
}