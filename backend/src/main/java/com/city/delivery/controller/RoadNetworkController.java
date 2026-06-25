package com.city.delivery.controller;

import com.city.delivery.common.Result;
import com.city.delivery.dto.request.PathPlanningRequest;
import com.city.delivery.dto.response.PathVO;
import com.city.delivery.service.RoadNetworkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/road-network")
@CrossOrigin
public class RoadNetworkController {
    
    @Autowired
    private RoadNetworkService roadNetworkService;
    
    @GetMapping("/data")
    public Result<Map<String, Object>> getNetworkData() {
        return Result.success(roadNetworkService.getNetworkData());
    }
    
    @PostMapping("/plan-path")
    public Result<PathVO> planPath(@RequestBody PathPlanningRequest request) {
        PathVO path = roadNetworkService.planPath(
                request.getStartX(), request.getStartY(), request.getStartZ(),
                request.getEndX(), request.getEndY(), request.getEndZ(),
                request.getType()
        );
        if (path != null) {
            return Result.success(path);
        }
        return Result.error("路径规划失败");
    }
}