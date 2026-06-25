package com.city.delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("building")
public class Building {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private String name;
    private Double latitude;
    private Double longitude;
    private Double x;
    private Double y;
    private Double z;
    private Double height;
    private String type;
    private String color;
    
    @TableField("is_warehouse")
    private Boolean isWarehouse;
    
    @TableField("is_landmark")
    private Boolean isLandmark;
    
    @TableField("bbox_min_x")
    private Double bboxMinX;
    
    @TableField("bbox_min_y")
    private Double bboxMinY;
    
    @TableField("bbox_min_z")
    private Double bboxMinZ;
    
    @TableField("bbox_max_x")
    private Double bboxMaxX;
    
    @TableField("bbox_max_y")
    private Double bboxMaxY;
    
    @TableField("bbox_max_z")
    private Double bboxMaxZ;
    
    private Integer deleted;
}