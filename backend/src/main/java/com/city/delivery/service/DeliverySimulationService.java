package com.city.delivery.service;

import com.city.delivery.entity.DeliveryOrder;

public interface DeliverySimulationService {
    
    void startSimulation(Long orderId);
    
    void stopSimulation(Long orderId);
    
    void stopAll();
}
