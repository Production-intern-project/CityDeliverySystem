package com.city.delivery.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.city.delivery.entity.RoadEdge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RoadEdgeMapper extends BaseMapper<RoadEdge> {
    
    List<RoadEdge> selectByFromNode(@Param("fromNode") Long fromNode);
}