package com.city.delivery.controller;

import com.city.delivery.common.Result;
import com.city.delivery.dto.response.BuildingVO;
import com.city.delivery.entity.RoadEdge;
import com.city.delivery.entity.RoadNode;
import com.city.delivery.service.BuildingService;
import com.city.delivery.service.RoadNetworkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/campus")
@CrossOrigin
public class CampusController {

    @Autowired
    private BuildingService buildingService;

    @Autowired
    private RoadNetworkService roadNetworkService;

    @GetMapping("/buildings")
    public Result<List<Map<String, Object>>> getCampusBuildings() {
        List<BuildingVO> buildings = buildingService.listAll();
        List<Map<String, Object>> result = buildings.stream().map(b -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", b.getId());
            map.put("name", b.getName());
            map.put("type", b.getType() != null ? b.getType().toUpperCase() : "OTHER");
            map.put("positionX", b.getX() != null ? b.getX() : 0);
            map.put("positionZ", b.getY() != null ? b.getY() : 0);
            map.put("width", b.getWidth() != null ? b.getWidth() : 40);
            map.put("depth", b.getDepth() != null ? b.getDepth() : 40);
            map.put("height", b.getHeight() != null ? b.getHeight() : 15);
            map.put("color", b.getColor() != null ? b.getColor() : getDefaultColor(b.getType()));
            map.put("floors", b.getHeight() != null ? (int) (b.getHeight() / 3) : 5);
            map.put("roofColor", "#8B7355");
            map.put("isWarehouse", b.getIsWarehouse() != null ? b.getIsWarehouse() : false);
            return map;
        }).collect(Collectors.toList());
        return Result.success(result);
    }

    @GetMapping("/roads")
    public Result<List<Map<String, Object>>> getCampusRoads() {
        List<RoadNode> nodes = roadNetworkService.getAllNodes();
        List<RoadEdge> edges = roadNetworkService.getAllEdges();

        List<Map<String, Object>> result = edges.stream().map(e -> {
            RoadNode fromNode = nodes.stream().filter(n -> n.getId().equals(e.getFromNode())).findFirst().orElse(null);
            RoadNode toNode = nodes.stream().filter(n -> n.getId().equals(e.getToNode())).findFirst().orElse(null);

            Map<String, Object> map = new HashMap<>();
            map.put("id", e.getId());
            map.put("startX", fromNode != null && fromNode.getX() != null ? fromNode.getX() : 0);
            map.put("startZ", fromNode != null && fromNode.getY() != null ? fromNode.getY() : 0);
            map.put("endX", toNode != null && toNode.getX() != null ? toNode.getX() : 0);
            map.put("endZ", toNode != null && toNode.getY() != null ? toNode.getY() : 0);
            map.put("roadType", "MAIN_PATH");
            map.put("weight", e.getWeight() != null ? e.getWeight() : 1);
            return map;
        }).collect(Collectors.toList());
        return Result.success(result);
    }

    private String getDefaultColor(String type) {
        if (type == null) return "#BDBDBD";
        switch (type.toUpperCase()) {
            case "CAFETERIA": return "#4CAF50";
            case "DORMITORY": return "#2196F3";
            case "TEACHING": return "#C8B28A";
            case "LIBRARY": return "#9C27B0";
            case "WAREHOUSE": return "#c06a4a";
            case "GATE": return "#795548";
            case "SQUARE": return "#FF9800";
            case "STADIUM": return "#00BCD4";
            case "LAB": return "#607D8B";
            default: return "#BDBDBD";
        }
    }
}
