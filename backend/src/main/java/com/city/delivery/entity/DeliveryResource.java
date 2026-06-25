package com.city.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("delivery_resource")
public class DeliveryResource {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private String name;
    private String type;
    private String status;
    
    private Double x;
    private Double y;
    private Double z;
    
    private Double speed;
    private Integer battery;
    
    @TableField("current_order_id")
    private Long currentOrderId;
    
    @TableField("warehouse_id")
    private Long warehouseId;
    
    @TableField("create_time")
    private LocalDateTime createTime;
    
    @TableField("update_time")
    private LocalDateTime updateTime;
    
    private Integer deleted;
}