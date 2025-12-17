package com.railway.servlet;

import com.railway.RailwayApp;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.util.Map;

public class LogoutServlet implements HttpHandler {
    
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        
        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(200, -1);
            return;
        }
        
        String response;
        
        if ("POST".equals(exchange.getRequestMethod())) {
            Map<String, String> params = RailwayApp.parseFormData(exchange.getRequestBody());
            String sessionId = params.get("sessionId");
            
            if (sessionId != null) {
                LoginServlet.removeSession(sessionId);
            }
            
            response = "{\"success\": true, \"message\": \"Logged out successfully\"}";
        } else {
            response = "{\"success\": true, \"message\": \"Logged out\"}";
        }
        
        exchange.sendResponseHeaders(200, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}
