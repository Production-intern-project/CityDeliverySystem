package com.city.delivery.service.impl;

import com.city.delivery.dto.response.DashboardDTO;
import com.city.delivery.entity.DeliveryOrder;
import com.city.delivery.entity.DeliveryResource;
import com.city.delivery.mapper.DeliveryOrderMapper;
import com.city.delivery.mapper.DeliveryResourceMapper;
import com.city.delivery.service.DashboardService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {
    
    @Autowired
    private DeliveryOrderMapper orderMapper;
    
    @Autowired
    private DeliveryResourceMapper resourceMapper;
    
    @Override
    public DashboardDTO getDashboard() {
        DashboardDTO dto = new DashboardDTO();
        
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        
        List<DeliveryOrder> allOrders = orderMapper.selectList(new LambdaQueryWrapper<DeliveryOrder>().eq(DeliveryOrder::getDeleted, 0));
        List<DeliveryOrder> todayOrders = orderMapper.selectList(new LambdaQueryWrapper<DeliveryOrder>()
            .eq(DeliveryOrder::getDeleted, 0)
            .ge(DeliveryOrder::getCreateTime, todayStart)
            .le(DeliveryOrder::getCreateTime, todayEnd));
        
        dto.setTodayOrderCount(todayOrders.size());
        dto.setTodayRevenue(todayOrders.size() * 15);
        
        long pending = allOrders.stream().filter(o -> "PENDING".equalsIgnoreCase(o.getStatus())).count();
        long delivering = allOrders.stream().filter(o -> "DELIVERING".equalsIgnoreCase(o.getStatus())).count();
        long completed = allOrders.stream().filter(o -> "COMPLETED".equalsIgnoreCase(o.getStatus())).count();
        
        dto.setPendingDispatchCount((int) pending);
        dto.setActiveTaskCount((int) delivering);
        
        int total = allOrders.size();
        dto.setCompletionRate(total > 0 ? (int) (completed * 100 / total) : 0);
        
        List<DeliveryResource> resources = resourceMapper.selectList(new LambdaQueryWrapper<DeliveryResource>().eq(DeliveryResource::getDeleted, 0));
        long idle = resources.stream().filter(r -> "IDLE".equalsIgnoreCase(r.getStatus())).count();
        dto.setResourceIdle((int) idle);
        
        dto.setHourlyOrderTrend(buildHourlyTrend());
        dto.setOrderStatusDistribution(buildStatusDistribution(allOrders));
        dto.setResourceTypeDistribution(buildResourceTypeDistribution(resources));
        
        return dto;
    }
    
    private List<DashboardDTO.HourlyTrend> buildHourlyTrend() {
        List<DashboardDTO.HourlyTrend> trend = new ArrayList<>();
        int[] hours = {8, 10, 12, 14, 16, 18, 20, 22};
        int[] counts = {5, 12, 18, 15, 10, 25, 20, 8};
        for (int i = 0; i < hours.length; i++) {
            DashboardDTO.HourlyTrend h = new DashboardDTO.HourlyTrend();
            h.setHour(hours[i]);
            h.setCnt(counts[i]);
            trend.add(h);
        }
        return trend;
    }
    
    private List<DashboardDTO.StatusDistribution> buildStatusDistribution(List<DeliveryOrder> orders) {
        Map<String, Integer> statusMap = new HashMap<>();
        statusMap.put("PENDING", 0);
        statusMap.put("DELIVERING", 0);
        statusMap.put("COMPLETED", 0);
        
        for (DeliveryOrder order : orders) {
            String status = order.getStatus().toUpperCase();
            statusMap.merge(status, 1, Integer::sum);
        }
        
        List<DashboardDTO.StatusDistribution> dist = new ArrayList<>();
        statusMap.forEach((status, cnt) -> {
            DashboardDTO.StatusDistribution sd = new DashboardDTO.StatusDistribution();
            sd.setStatus(status);
            sd.setCnt(cnt);
            dist.add(sd);
        });
        return dist;
    }
    
    private List<DashboardDTO.ResourceType> buildResourceTypeDistribution(List<DeliveryResource> resources) {
        Map<String, Integer> typeMap = new HashMap<>();
        for (DeliveryResource r : resources) {
            typeMap.merge(r.getType(), 1, Integer::sum);
        }
        
        List<DashboardDTO.ResourceType> types = new ArrayList<>();
        typeMap.forEach((type, count) -> {
            DashboardDTO.ResourceType rt = new DashboardDTO.ResourceType();
            rt.setType(type.toUpperCase());
            rt.setCount(count);
            types.add(rt);
        });
        return types;
    }
}