package ru.is.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.util.HashMap;
import java.util.Map;

@Controller
public class WebSocketController {
    
    @MessageMapping("/product/change")
    @SendTo("/topic/products")
    public Map<String, Object> productChange(Map<String, Object> message) {
        Map<String, Object> response = new HashMap<>();
        response.put("type", message.get("type")); // CREATE, UPDATE, DELETE
        response.put("product", message.get("product"));
        return response;
    }
    
    @MessageMapping("/organization/change")
    @SendTo("/topic/organizations")
    public Map<String, Object> organizationChange(Map<String, Object> message) {
        Map<String, Object> response = new HashMap<>();
        response.put("type", message.get("type")); // CREATE, UPDATE, DELETE
        response.put("organization", message.get("organization"));
        return response;
    }
}


