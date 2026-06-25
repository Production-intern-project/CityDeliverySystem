package com.city.delivery.service.impl;

import com.city.delivery.entity.DeliveryResource;
import com.city.delivery.mapper.DeliveryResourceMapper;
import com.city.delivery.service.DeliveryResourceService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeliveryResourceServiceImpl implements DeliveryResourceService {
    
    @Autowired
    private DeliveryResourceMapper resourceMapper;
    
    @Override
    public List<DeliveryResource> listAll() {
        LambdaQueryWrapper<DeliveryResource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeliveryResource::getDeleted, 0);
        return resourceMapper.selectList(wrapper);
    }
    
    @Override
    public List<DeliveryResource> listByType(String type) {
        return resourceMapper.selectByType(type);
    }
    
    @Override
    public DeliveryResource getById(Long id) {
        return resourceMapper.selectById(id);
    }
    
    @Override
    public DeliveryResource allocateResource(String type, Long warehouseId) {
        List<DeliveryResource> available = resourceMapper.selectAvailable(type);
        if (available.isEmpty()) {
            return null;
        }
        
        DeliveryResource resource = available.get(0);
        resource.setStatus("WORKING");
        resource.setCurrentOrderId(warehouseId);
        resource.setUpdateTime(LocalDateTime.now());
        resourceMapper.updateById(resource);
        
        return resource;
    }
    
    @Override
    public void updatePosition(Long id, Double x, Double y, Double z) {
        DeliveryResource resource = resourceMapper.selectById(id);
        if (resource != null) {
            resource.setX(x);
            resource.setY(y);
            resource.setZ(z);
            resource.setUpdateTime(LocalDateTime.now());
            resourceMapper.updateById(resource);
        }
    }
    
    @Override
    public void releaseResource(Long id) {
        if (id == null) {
            return;
        }
        DeliveryResource resource = resourceMapper.selectById(id);
        if (resource != null) {
            resource.setStatus("IDLE");
            resource.setCurrentOrderId(null);
            resource.setUpdateTime(LocalDateTime.now());
            resourceMapper.updateById(resource);
        }
    }
}