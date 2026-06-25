package com.city.delivery.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class DashboardDTO {
    
    private Integer todayOrderCount;
    private Integer todayRevenue;
    private Integer pendingDispatchCount;
    private Integer activeTaskCount;
    private Integer resourceIdle;
    private Integer completionRate;
    
    private List<HourlyTrend> hourlyOrderTrend;
    private List<StatusDistribution> orderStatusDistribution;
    private List<ResourceType> resourceTypeDistribution;
    
    @Data
    public static class HourlyTrend {
        private Integer hour;
        private Integer cnt;
    }
    
    @Data
    public static class StatusDistribution {
        private String status;
        private Integer cnt;
    }
    
    @Data
    public static class ResourceType {
        private String type;
        private Integer count;
    }
}