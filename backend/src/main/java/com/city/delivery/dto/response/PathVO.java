package com.city.delivery.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class PathVO {
    
    private List<PointVO> points;
    private Double totalDistance;
    private Integer estimatedTime;
    
    @Data
    public static class PointVO {
        private Double x;
        private Double y;
        private Double z;
    }
}