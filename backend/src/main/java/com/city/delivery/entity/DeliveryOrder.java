package com.city.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("delivery_order")
public class DeliveryOrder {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private String orderNo;
    private String status;
    
    @TableField("source_building_id")
    private Long sourceBuildingId;
    
    @TableField("target_building_id")
    private Long targetBuildingId;
    
    @TableField("warehouse_id")
    private Long warehouseId;
    
    @TableField("resource_id")
    private Long resourceId;
    
    @TableField("delivery_type")
    private String deliveryType;
    
    @TableField("estimated_time")
    private Integer estimatedTime;
    
    @TableField("create_time")
    private LocalDateTime createTime;
    
    @TableField("update_time")
    private LocalDateTime updateTime;
    
    private Integer deleted;
}