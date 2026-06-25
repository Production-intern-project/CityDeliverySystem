package com.city.delivery.controller;

import com.city.delivery.common.Result;
import com.city.delivery.dto.request.CreateOrderRequest;
import com.city.delivery.dto.response.OrderVO;
import com.city.delivery.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @PostMapping
    public Result<OrderVO> createOrder(@RequestBody CreateOrderRequest request) {
        return Result.success(orderService.createOrder(request));
    }
    
    @GetMapping
    public Result<List<OrderVO>> listOrders() {
        return Result.success(orderService.listAll());
    }
    
    @GetMapping("/{id}")
    public Result<OrderVO> getOrder(@PathVariable Long id) {
        return Result.success(orderService.getById(id));
    }
    
    @PutMapping("/{id}/status")
    public Result<OrderVO> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        return Result.success(orderService.updateStatus(id, status));
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return Result.success(null);
    }
    
    @PostMapping("/plan-route")
    public Result<Map<String, Object>> planRoute(@RequestBody CreateOrderRequest request) {
        Map<String, Object> route = orderService.planRoute(request);
        return Result.success(route);
    }
}