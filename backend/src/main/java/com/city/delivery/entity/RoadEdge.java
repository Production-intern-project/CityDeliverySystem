package com.city.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("road_edge")
public class RoadEdge {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private Long fromNode;
    
    private Long toNode;
    
    private Double weight;
    private Integer deleted;
}