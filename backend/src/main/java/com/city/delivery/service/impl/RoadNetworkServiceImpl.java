package com.city.delivery.service.impl;

import com.city.delivery.algorithm.AStarAlgorithm;
import com.city.delivery.dto.response.PathVO;
import com.city.delivery.entity.RoadEdge;
import com.city.delivery.entity.RoadNode;
import com.city.delivery.mapper.RoadEdgeMapper;
import com.city.delivery.mapper.RoadNodeMapper;
import com.city.delivery.service.RoadNetworkService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoadNetworkServiceImpl implements RoadNetworkService {
    
    @Autowired
    private RoadNodeMapper roadNodeMapper;
    
    @Autowired
    private RoadEdgeMapper roadEdgeMapper;
    
    @Autowired
    private AStarAlgorithm aStarAlgorithm;
    
    @Override
    public Map<String, Object> getNetworkData() {
        LambdaQueryWrapper<RoadNode> nodeWrapper = new LambdaQueryWrapper<>();
        nodeWrapper.eq(RoadNode::getDeleted, 0);
        List<RoadNode> nodes = roadNodeMapper.selectList(nodeWrapper);
        
        LambdaQueryWrapper<RoadEdge> edgeWrapper = new LambdaQueryWrapper<>();
        edgeWrapper.eq(RoadEdge::getDeleted, 0);
        List<RoadEdge> edges = roadEdgeMapper.selectList(edgeWrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("nodes", nodes);
        result.put("edges", edges);
        return result;
    }
    
    @Override
    public List<RoadNode> getAllNodes() {
        LambdaQueryWrapper<RoadNode> nodeWrapper = new LambdaQueryWrapper<>();
        nodeWrapper.eq(RoadNode::getDeleted, 0);
        return roadNodeMapper.selectList(nodeWrapper);
    }
    
    @Override
    public List<RoadEdge> getAllEdges() {
        LambdaQueryWrapper<RoadEdge> edgeWrapper = new LambdaQueryWrapper<>();
        edgeWrapper.eq(RoadEdge::getDeleted, 0);
        return roadEdgeMapper.selectList(edgeWrapper);
    }
    
    @Override
    public PathVO planPath(Double startX, Double startY, Double startZ, Double endX, Double endY, Double endZ, String type) {
        if ("UAV".equalsIgnoreCase(type)) {
            return planUavPath(startX, startY, startZ, endX, endY, endZ);
        }
        
        LambdaQueryWrapper<RoadNode> nodeWrapper = new LambdaQueryWrapper<>();
        nodeWrapper.eq(RoadNode::getDeleted, 0);
        List<RoadNode> nodes = roadNodeMapper.selectList(nodeWrapper);
        
        LambdaQueryWrapper<RoadEdge> edgeWrapper = new LambdaQueryWrapper<>();
        edgeWrapper.eq(RoadEdge::getDeleted, 0);
        List<RoadEdge> edges = roadEdgeMapper.selectList(edgeWrapper);
        
        List<Long[]> edgeList = edges.stream()
                .map(e -> new Long[]{e.getFromNode(), e.getToNode()})
                .collect(Collectors.toList());
        
        aStarAlgorithm.buildGraph(nodes, edgeList);
        
        List<AStarAlgorithm.Node> pathNodes = aStarAlgorithm.findPath(startX, startY, endX, endY);
        
        if (pathNodes == null || pathNodes.isEmpty()) {
            return null;
        }
        
        PathVO pathVO = new PathVO();
        List<PathVO.PointVO> points = new ArrayList<>();
        
        PathVO.PointVO startPoint = new PathVO.PointVO();
        startPoint.setX(startX);
        startPoint.setY(startY);
        startPoint.setZ(startZ);
        points.add(startPoint);
        
        for (AStarAlgorithm.Node node : pathNodes) {
            PathVO.PointVO point = new PathVO.PointVO();
            point.setX(node.getX());
            point.setY(node.getY());
            point.setZ(startZ);
            points.add(point);
        }
        
        PathVO.PointVO endPoint = new PathVO.PointVO();
        endPoint.setX(endX);
        endPoint.setY(endY);
        endPoint.setZ(endZ);
        points.add(endPoint);
        
        pathVO.setPoints(points);
        pathVO.setTotalDistance(calculateDistance(points));
        pathVO.setEstimatedTime((int) (pathVO.getTotalDistance() / 10));
        
        return pathVO;
    }
    
    private PathVO planUavPath(Double startX, Double startY, Double startZ, Double endX, Double endY, Double endZ) {
        PathVO pathVO = new PathVO();
        List<PathVO.PointVO> points = new ArrayList<>();
        
        PathVO.PointVO startPoint = new PathVO.PointVO();
        startPoint.setX(startX);
        startPoint.setY(startY);
        startPoint.setZ(startZ);
        points.add(startPoint);
        
        PathVO.PointVO endPoint = new PathVO.PointVO();
        endPoint.setX(endX);
        endPoint.setY(endY);
        endPoint.setZ(endZ);
        points.add(endPoint);
        
        pathVO.setPoints(points);
        pathVO.setTotalDistance(calculateDistance(points));
        pathVO.setEstimatedTime((int) (pathVO.getTotalDistance() / 30));
        
        return pathVO;
    }
    
    private Double calculateDistance(List<PathVO.PointVO> points) {
        Double distance = 0.0;
        for (int i = 0; i < points.size() - 1; i++) {
            PathVO.PointVO p1 = points.get(i);
            PathVO.PointVO p2 = points.get(i + 1);
            distance += Math.sqrt(
                    Math.pow(p2.getX() - p1.getX(), 2) +
                    Math.pow(p2.getY() - p1.getY(), 2) +
                    Math.pow(p2.getZ() - p1.getZ(), 2)
            );
        }
        return distance;
    }
}