package com.city.delivery.service.impl;

import com.city.delivery.dto.response.PathVO;
import com.city.delivery.entity.Building;
import com.city.delivery.entity.DeliveryOrder;
import com.city.delivery.entity.DeliveryResource;
import com.city.delivery.mapper.BuildingMapper;
import com.city.delivery.mapper.DeliveryOrderMapper;
import com.city.delivery.mapper.DeliveryResourceMapper;
import com.city.delivery.service.DeliverySimulationService;
import com.city.delivery.service.RoadNetworkService;
import com.city.delivery.websocket.DeliveryWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class DeliverySimulationServiceImpl implements DeliverySimulationService {
    
    @Autowired
    private DeliveryOrderMapper orderMapper;
    
    @Autowired
    private BuildingMapper buildingMapper;
    
    @Autowired
    private DeliveryResourceMapper resourceMapper;
    
    @Autowired
    private RoadNetworkService roadNetworkService;
    
    @Autowired
    private DeliveryWebSocketHandler webSocketHandler;
    
    private final Map<Long, SimulationState> simulations = new ConcurrentHashMap<>();
    
    private static class SimulationState {
        Long orderId;
        List<PathVO.PointVO> path;
        int currentIndex;
        double progress;
        AtomicBoolean running = new AtomicBoolean(false);
        Long resourceId;
        String deliveryType;
        
        SimulationState(Long orderId, List<PathVO.PointVO> path, Long resourceId, String deliveryType) {
            this.orderId = orderId;
            this.path = path;
            this.currentIndex = 0;
            this.progress = 0;
            this.resourceId = resourceId;
            this.deliveryType = deliveryType;
        }
    }
    
    @Override
    public void startSimulation(Long orderId) {
        if (simulations.containsKey(orderId)) {
            return;
        }
        
        DeliveryOrder order = orderMapper.selectById(orderId);
        if (order == null || order.getResourceId() == null) {
            return;
        }
        
        Building source = buildingMapper.selectById(order.getSourceBuildingId());
        Building target = buildingMapper.selectById(order.getTargetBuildingId());
        
        if (source == null || target == null) {
            return;
        }
        
        PathVO pathVO = roadNetworkService.planPath(
                source.getX(), source.getY(), 0.0,
                target.getX(), target.getY(), 0.0,
                order.getDeliveryType()
        );
        
        if (pathVO == null || pathVO.getPoints() == null || pathVO.getPoints().isEmpty()) {
            return;
        }
        
        SimulationState state = new SimulationState(orderId, pathVO.getPoints(), order.getResourceId(), order.getDeliveryType());
        state.running.set(true);
        simulations.put(orderId, state);
        
        // 广播路径给前端
        webSocketHandler.broadcast(Map.of(
                "type", "DELIVERY_PATH",
                "data", Map.of(
                        "orderId", orderId,
                        "path", pathVO.getPoints().stream().map(p -> Map.of("x", p.getX(), "y", p.getY(), "z", p.getZ())).toList(),
                        "type", order.getDeliveryType()
                )
        ));
        
        order.setStatus("DELIVERING");
        order.setUpdateTime(java.time.LocalDateTime.now());
        orderMapper.updateById(order);
        
        webSocketHandler.pushOrderStatus(orderId, "DELIVERING");
    }
    
    @Override
    public void stopSimulation(Long orderId) {
        SimulationState state = simulations.remove(orderId);
        if (state != null) {
            state.running.set(false);
            
            DeliveryOrder order = orderMapper.selectById(orderId);
            if (order != null) {
                order.setStatus("COMPLETED");
                order.setUpdateTime(java.time.LocalDateTime.now());
                orderMapper.updateById(order);
                
                webSocketHandler.pushOrderStatus(orderId, "COMPLETED");
            }
        }
    }
    
    @Override
    public void stopAll() {
        for (Long orderId : simulations.keySet()) {
            stopSimulation(orderId);
        }
    }
    
    @Scheduled(fixedRate = 100)
    public void updatePositions() {
        for (SimulationState state : simulations.values()) {
            if (!state.running.get()) {
                continue;
            }
            
            if (state.path.size() < 2) {
                stopSimulation(state.orderId);
                continue;
            }
            
            // 根据配送类型设置速度
            double speed = "UAV".equalsIgnoreCase(state.deliveryType) ? 0.008 : 0.004;
            state.progress += speed;
            
            if (state.progress >= 1.0) {
                stopSimulation(state.orderId);
                continue;
            }
            
            // 计算当前位置
            double totalSegments = state.path.size() - 1;
            double segmentProgress = state.progress * totalSegments;
            int segmentIndex = (int) segmentProgress;
            double t = segmentProgress - segmentIndex;
            
            if (segmentIndex >= state.path.size() - 1) {
                segmentIndex = state.path.size() - 2;
                t = 1.0;
            }
            
            PathVO.PointVO p1 = state.path.get(segmentIndex);
            PathVO.PointVO p2 = state.path.get(Math.min(segmentIndex + 1, state.path.size() - 1));
            
            double x = p1.getX() + (p2.getX() - p1.getX()) * t;
            double y = p1.getY() + (p2.getY() - p1.getY()) * t;
            double z = p1.getZ() + (p2.getZ() - p1.getZ()) * t;
            
            DeliveryResource resource = resourceMapper.selectById(state.resourceId);
            if (resource != null) {
                resource.setX(x);
                resource.setY(y);
                resource.setZ(z);
                resource.setUpdateTime(java.time.LocalDateTime.now());
                resourceMapper.updateById(resource);
                
                webSocketHandler.pushResourceLocation(
                        state.resourceId,
                        x, y, z,
                        state.deliveryType
                );
            }
        }
    }
}
