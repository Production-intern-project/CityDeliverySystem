package com.city.delivery.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.city.delivery.entity.DeliveryResource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DeliveryResourceMapper extends BaseMapper<DeliveryResource> {
    
    List<DeliveryResource> selectByType(@Param("type") String type);
    
    List<DeliveryResource> selectAvailable(@Param("type") String type);
}