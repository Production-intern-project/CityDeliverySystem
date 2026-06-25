package com.city.delivery.service;

import com.city.delivery.dto.request.CreateOrderRequest;
import com.city.delivery.dto.response.OrderVO;

import java.util.List;
import java.util.Map;

public interface OrderService {
    
    OrderVO createOrder(CreateOrderRequest request);
    
    OrderVO getById(Long id);
    
    List<OrderVO> listAll();
    
    OrderVO updateStatus(Long id, String status);
    
    void deleteOrder(Long id);
    
    Map<String, Object> planRoute(CreateOrderRequest request);
}