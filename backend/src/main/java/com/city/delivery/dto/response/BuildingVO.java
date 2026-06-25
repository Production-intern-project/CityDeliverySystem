package com.city.delivery.dto.response;

import com.city.delivery.entity.Building;
import lombok.Data;

@Data
public class BuildingVO {
    
    private Long id;
    private String name;
    private Double x;
    private Double y;
    private Double z;
    private Double height;
    private String type;
    private String color;
    private Boolean isWarehouse;
    private Boolean isLandmark;
    private Double width;
    private Double depth;
    
    public static BuildingVO fromEntity(Building building) {
        BuildingVO vo = new BuildingVO();
        vo.setId(building.getId());
        vo.setName(building.getName());
        vo.setX(building.getX());
        vo.setY(building.getY());
        vo.setZ(building.getZ());
        vo.setHeight(building.getHeight());
        vo.setType(building.getType());
        vo.setColor(building.getColor());
        vo.setIsWarehouse(building.getIsWarehouse());
        vo.setIsLandmark(building.getIsLandmark());
        if (building.getBboxMaxX() != null && building.getBboxMinX() != null) {
            vo.setWidth(building.getBboxMaxX() - building.getBboxMinX());
        } else {
            vo.setWidth(40.0);
        }
        if (building.getBboxMaxZ() != null && building.getBboxMinZ() != null) {
            vo.setDepth(building.getBboxMaxZ() - building.getBboxMinZ());
        } else {
            vo.setDepth(40.0);
        }
        return vo;
    }
    
    public Double getPositionX() {
        return this.getX();
    }
    
    public Double getPositionZ() {
        return this.getY();
    }
}