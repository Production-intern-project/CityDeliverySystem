package com.city.delivery.controller;

import com.city.delivery.common.Result;
import com.city.delivery.entity.DeliveryResource;
import com.city.delivery.service.DeliveryResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resources")
@CrossOrigin
public class DeliveryResourceController {
    
    @Autowired
    private DeliveryResourceService resourceService;
    
    @GetMapping
    public Result<List<DeliveryResource>> listResources() {
        return Result.success(resourceService.listAll());
    }
    
    @GetMapping("/type/{type}")
    public Result<List<DeliveryResource>> listByType(@PathVariable String type) {
        return Result.success(resourceService.listByType(type));
    }
    
    @GetMapping("/{id}")
    public Result<DeliveryResource> getResource(@PathVariable Long id) {
        return Result.success(resourceService.getById(id));
    }
    
    @PutMapping("/{id}/position")
    public Result<Void> updatePosition(
            @PathVariable Long id,
            @RequestParam Double x,
            @RequestParam Double y,
            @RequestParam Double z
    ) {
        resourceService.updatePosition(id, x, y, z);
        return Result.success(null);
    }
}