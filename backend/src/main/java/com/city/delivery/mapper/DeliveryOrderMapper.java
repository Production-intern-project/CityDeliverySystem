package com.city.delivery.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.city.delivery.entity.DeliveryOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DeliveryOrderMapper extends BaseMapper<DeliveryOrder> {
}