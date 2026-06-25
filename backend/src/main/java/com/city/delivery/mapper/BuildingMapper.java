package com.city.delivery.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.city.delivery.entity.Building;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BuildingMapper extends BaseMapper<Building> {
    
    List<Building> selectByType(@Param("type") String type);
    
    List<Building> selectWarehouses();
    
    Building selectNearestBuilding(@Param("x") Double x, @Param("y") Double y);
}