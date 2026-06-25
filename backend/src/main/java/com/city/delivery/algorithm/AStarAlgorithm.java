package com.city.delivery.algorithm;

import com.city.delivery.entity.RoadNode;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class AStarAlgorithm {
    
    @Data
    public static class Node {
        private Long id;
        private Double x;
        private Double y;
        private Double z;
        private Double g;
        private Double h;
        private Double f;
        private Node parent;
        
        public Node(Long id, Double x, Double y, Double z) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.z = z;
            this.g = Double.MAX_VALUE;
            this.h = 0.0;
            this.f = Double.MAX_VALUE;
        }
        
        public Node() {}
        
        public void calculateF() {
            this.f = this.g + this.h;
        }
    }
    
    private Map<Long, Node> nodeMap = new HashMap<>();
    private Map<Long, List<Long>> adjacencyList = new HashMap<>();
    
    public void buildGraph(List<RoadNode> nodes, List<Long[]> edges) {
        nodeMap.clear();
        adjacencyList.clear();
        
        for (RoadNode node : nodes) {
            nodeMap.put(node.getNodeId(), new Node(node.getNodeId(), node.getX(), node.getY(), node.getZ()));
            adjacencyList.put(node.getNodeId(), new ArrayList<>());
        }
        
        for (Long[] edge : edges) {
            adjacencyList.get(edge[0]).add(edge[1]);
            adjacencyList.get(edge[1]).add(edge[0]);
        }
    }
    
    private Double heuristic(Node a, Node b) {
        return Math.sqrt(Math.pow(a.getX() - b.getX(), 2) + Math.pow(a.getY() - b.getY(), 2));
    }
    
    private Double distance(Node a, Node b) {
        return Math.sqrt(Math.pow(a.getX() - b.getX(), 2) + Math.pow(a.getY() - b.getY(), 2));
    }
    
    public List<Node> findPath(Double startX, Double startY, Double endX, Double endY) {
        Node startNode = findNearestNode(startX, startY);
        Node endNode = findNearestNode(endX, endY);
        
        if (startNode == null || endNode == null) {
            return null;
        }
        
        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingDouble(n -> n.getF()));
        Set<Node> closedSet = new HashSet<>();
        
        startNode.setG(0.0);
        startNode.setH(heuristic(startNode, endNode));
        startNode.calculateF();
        openSet.add(startNode);
        
        while (!openSet.isEmpty()) {
            Node current = openSet.poll();
            
            if (current.getId().equals(endNode.getId())) {
                return reconstructPath(current);
            }
            
            closedSet.add(current);
            
            for (Long neighborId : adjacencyList.get(current.getId())) {
                Node neighbor = nodeMap.get(neighborId);
                
                if (closedSet.contains(neighbor)) {
                    continue;
                }
                
                Double tentativeG = current.getG() + distance(current, neighbor);
                
                if (tentativeG < neighbor.getG()) {
                    neighbor.setParent(current);
                    neighbor.setG(tentativeG);
                    neighbor.setH(heuristic(neighbor, endNode));
                    neighbor.calculateF();
                    
                    if (!openSet.contains(neighbor)) {
                        openSet.add(neighbor);
                    }
                }
            }
        }
        
        return null;
    }
    
    private Node findNearestNode(Double x, Double y) {
        Node nearest = null;
        Double minDist = Double.MAX_VALUE;
        
        for (Node node : nodeMap.values()) {
            Double dist = Math.sqrt(Math.pow(node.getX() - x, 2) + Math.pow(node.getY() - y, 2));
            if (dist < minDist) {
                minDist = dist;
                nearest = node;
            }
        }
        
        return nearest;
    }
    
    private List<Node> reconstructPath(Node endNode) {
        List<Node> path = new ArrayList<>();
        Node current = endNode;
        
        while (current != null) {
            path.add(current);
            current = current.getParent();
        }
        
        Collections.reverse(path);
        return path;
    }
}