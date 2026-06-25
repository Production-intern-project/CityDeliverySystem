package com.city.delivery.dto.request;

import lombok.Data;

@Data
public class PathPlanningRequest {
    
    private Double startX;
    private Double startY;
    private Double startZ;
    private Double endX;
    private Double endY;
    private Double endZ;
    private String type;
}