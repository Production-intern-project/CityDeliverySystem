package com.city.delivery.controller;

import com.city.delivery.common.Result;
import com.city.delivery.dto.response.BuildingVO;
import com.city.delivery.service.BuildingService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/buildings")
@CrossOrigin
public class BuildingController {
    
    @Autowired
    private BuildingService buildingService;
    
    @GetMapping
    public Result<IPage<BuildingVO>> listBuildings(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String name) {
        return Result.success(buildingService.listPage(page, size, name));
    }
    
    @GetMapping("/warehouses")
    public Result<List<BuildingVO>> listWarehouses() {
        return Result.success(buildingService.listWarehouses());
    }
    
    @GetMapping("/{id}")
    public Result<BuildingVO> getBuilding(@PathVariable Long id) {
        return Result.success(buildingService.getById(id));
    }
    
    @GetMapping("/search")
    public Result<BuildingVO> searchByName(@RequestParam String name) {
        return Result.success(buildingService.searchByName(name));
    }
    
    @GetMapping("/nearest")
    public Result<BuildingVO> findNearest(@RequestParam Double x, @RequestParam Double y) {
        return Result.success(buildingService.findNearest(x, y));
    }
}
