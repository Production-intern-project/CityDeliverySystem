package com.city.delivery.dto.response;

import com.city.delivery.entity.DeliveryOrder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderVO {
    
    private Long id;
    private String orderNo;
    private String status;
    private Long sourceBuildingId;
    private Long targetBuildingId;
    private Long warehouseId;
    private Long resourceId;
    private String deliveryType;
    private Integer estimatedTime;
    private LocalDateTime createTime;
    
    // Additional fields for display
    private String warehouseName;
    private String destinationName;
    private String sourceName;
    private String targetName;
    
    public static OrderVO fromEntity(DeliveryOrder order) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setStatus(order.getStatus());
        vo.setSourceBuildingId(order.getSourceBuildingId());
        vo.setTargetBuildingId(order.getTargetBuildingId());
        vo.setWarehouseId(order.getWarehouseId());
        vo.setResourceId(order.getResourceId());
        vo.setDeliveryType(order.getDeliveryType());
        vo.setEstimatedTime(order.getEstimatedTime());
        vo.setCreateTime(order.getCreateTime());
        return vo;
    }
}