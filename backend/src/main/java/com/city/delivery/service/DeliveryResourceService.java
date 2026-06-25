package com.city.delivery.service;

import com.city.delivery.entity.DeliveryResource;

import java.util.List;

public interface DeliveryResourceService {
    
    List<DeliveryResource> listAll();
    
    List<DeliveryResource> listByType(String type);
    
    DeliveryResource getById(Long id);
    
    DeliveryResource allocateResource(String type, Long warehouseId);
    
    void updatePosition(Long id, Double x, Double y, Double z);
    
    void releaseResource(Long id);
}