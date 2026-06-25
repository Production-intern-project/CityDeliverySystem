package com.city.delivery.service.impl;

import com.city.delivery.dto.request.CreateOrderRequest;
import com.city.delivery.dto.response.OrderVO;
import com.city.delivery.dto.response.PathVO;
import com.city.delivery.entity.Building;
import com.city.delivery.entity.DeliveryOrder;
import com.city.delivery.entity.DeliveryResource;
import com.city.delivery.mapper.BuildingMapper;
import com.city.delivery.mapper.DeliveryOrderMapper;
import com.city.delivery.service.DeliveryResourceService;
import com.city.delivery.service.DeliverySimulationService;
import com.city.delivery.service.OrderService;
import com.city.delivery.service.RoadNetworkService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {
    
    @Autowired
    private DeliveryOrderMapper orderMapper;
    
    @Autowired
    private BuildingMapper buildingMapper;
    
    @Autowired
    private DeliveryResourceService deliveryResourceService;
    
    @Autowired
    private DeliverySimulationService deliverySimulationService;
    
    @Autowired
    private RoadNetworkService roadNetworkService;
    
    @Override
    @Transactional
    public OrderVO createOrder(CreateOrderRequest request) {
        DeliveryOrder order = new DeliveryOrder();
        order.setOrderNo("ORD" + System.currentTimeMillis());
        order.setStatus("PENDING");
        order.setSourceBuildingId(request.getSourceBuildingId());
        order.setTargetBuildingId(request.getTargetBuildingId());
        order.setWarehouseId(request.getWarehouseId());
        order.setDeliveryType(request.getDeliveryType());
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        order.setDeleted(0);
        
        orderMapper.insert(order);
        
        DeliveryResource resource = deliveryResourceService.allocateResource(request.getDeliveryType(), request.getWarehouseId());
        if (resource != null) {
            order.setResourceId(resource.getId());
            orderMapper.updateById(order);
            // 启动配送模拟（异步执行）
            deliverySimulationService.startSimulation(order.getId());
        }
        
        return OrderVO.fromEntity(order);
    }
    
    @Override
    public OrderVO getById(Long id) {
        DeliveryOrder order = orderMapper.selectById(id);
        if (order == null) return null;
        return toVOWithNames(order);
    }
    
    @Override
    public List<OrderVO> listAll() {
        LambdaQueryWrapper<DeliveryOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeliveryOrder::getDeleted, 0);
        return orderMapper.selectList(wrapper).stream()
                .map(this::toVOWithNames)
                .collect(Collectors.toList());
    }
    
    private OrderVO toVOWithNames(DeliveryOrder order) {
        OrderVO vo = OrderVO.fromEntity(order);
        
        // Load building names
        Building warehouse = buildingMapper.selectById(order.getWarehouseId());
        if (warehouse != null) {
            vo.setWarehouseName(warehouse.getName());
            vo.setSourceName(warehouse.getName());
        }
        
        Building target = buildingMapper.selectById(order.getTargetBuildingId());
        if (target != null) {
            vo.setDestinationName(target.getName());
            vo.setTargetName(target.getName());
        }
        
        return vo;
    }
    
    @Override
    public OrderVO updateStatus(Long id, String status) {
        DeliveryOrder order = orderMapper.selectById(id);
        if (order != null) {
            order.setStatus(status);
            order.setUpdateTime(LocalDateTime.now());
            orderMapper.updateById(order);
            
            if ("COMPLETED".equals(status) || "CANCELLED".equals(status)) {
                deliveryResourceService.releaseResource(order.getResourceId());
            }
        }
        return OrderVO.fromEntity(order);
    }
    
    @Override
    @Transactional
    public void deleteOrder(Long id) {
        DeliveryOrder order = orderMapper.selectById(id);
        if (order != null) {
            order.setDeleted(1);
            order.setUpdateTime(LocalDateTime.now());
            orderMapper.updateById(order);
            
            deliveryResourceService.releaseResource(order.getResourceId());
        }
    }
    
    @Override
    public Map<String, Object> planRoute(CreateOrderRequest request) {
        Map<String, Object> result = new HashMap<>();
        
        Building source = buildingMapper.selectById(request.getSourceBuildingId());
        Building target = buildingMapper.selectById(request.getTargetBuildingId());
        
        if (source == null || target == null) {
            result.put("path", List.of());
            result.put("distance", 0);
            return result;
        }
        
        Double startX = source.getX() != null ? source.getX() : 0;
        Double startY = source.getY() != null ? source.getY() : 0;
        Double startZ = source.getZ() != null ? source.getZ() : 0;
        
        Double endX = target.getX() != null ? target.getX() : 0;
        Double endY = target.getY() != null ? target.getY() : 0;
        Double endZ = target.getZ() != null ? target.getZ() : 0;
        
        PathVO pathVO = roadNetworkService.planPath(startX, startY, startZ, endX, endY, endZ, request.getDeliveryType());
        
        if (pathVO == null || pathVO.getPoints() == null || pathVO.getPoints().isEmpty()) {
            result.put("path", List.of());
            result.put("distance", 0);
            return result;
        }
        
        result.put("path", pathVO.getPoints());
        result.put("distance", pathVO.getTotalDistance());
        
        return result;
    }
}