package com.city.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("road_node")
public class RoadNode {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private Long nodeId;
    
    private Double x;
    private Double y;
    private Double z;
    private Integer deleted;
}