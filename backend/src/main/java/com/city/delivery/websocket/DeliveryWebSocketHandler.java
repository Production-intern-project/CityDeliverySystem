package com.city.delivery.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DeliveryWebSocketHandler extends TextWebSocketHandler {
    
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.put(session.getId(), session);
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session.getId());
    }
    
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
    }
    
    public void broadcast(Map<String, Object> data) {
        String json;
        try {
            json = objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            return;
        }
        
        for (WebSocketSession session : sessions.values()) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(json));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    public void pushResourceLocation(Long resourceId, Double x, Double y, Double z, String type) {
        broadcast(Map.of(
                "type", "RESOURCE_LOCATION",
                "data", Map.of(
                        "resourceId", resourceId,
                        "x", x,
                        "y", y,
                        "z", z,
                        "type", type
                ),
                "timestamp", System.currentTimeMillis()
        ));
    }
    
    public void pushOrderStatus(Long orderId, String status) {
        broadcast(Map.of(
                "type", "ORDER_STATUS",
                "data", Map.of(
                        "orderId", orderId,
                        "status", status
                ),
                "timestamp", System.currentTimeMillis()
        ));
    }
}