package com.city.delivery.service;

import com.city.delivery.dto.response.PathVO;
import com.city.delivery.entity.RoadEdge;
import com.city.delivery.entity.RoadNode;

import java.util.List;
import java.util.Map;

public interface RoadNetworkService {
    
    Map<String, Object> getNetworkData();
    
    PathVO planPath(Double startX, Double startY, Double startZ, Double endX, Double endY, Double endZ, String type);
    
    List<RoadNode> getAllNodes();
    
    List<RoadEdge> getAllEdges();
}