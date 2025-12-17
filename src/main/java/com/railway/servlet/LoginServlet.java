package com.railway.servlet;

import com.railway.dao.UserDAO;
import com.railway.model.User;
import com.railway.RailwayApp;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.util.Map;

public class LoginServlet implements HttpHandler {
    private UserDAO userDAO = new UserDAO();
    private static Map<String, User> sessions = new java.util.concurrent.ConcurrentHashMap<>();
    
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
        int statusCode = 200;
        
        if ("POST".equals(exchange.getRequestMethod())) {
            Map<String, String> params = RailwayApp.parseFormData(exchange.getRequestBody());
            String email = params.get("email");
            String password = params.get("password");
            
            User user = userDAO.login(email, password);
            
            if (user != null) {
                String sessionId = java.util.UUID.randomUUID().toString();
                sessions.put(sessionId, user);
                response = "{\"success\": true, \"message\": \"Login successful\", \"sessionId\": \"" + sessionId + "\", \"userName\": \"" + user.getName() + "\", \"userId\": " + user.getUserId() + "}";
            } else {
                statusCode = 401;
                response = "{\"success\": false, \"message\": \"Invalid email or password\"}";
            }
        } else {
            statusCode = 405;
            response = "{\"success\": false, \"message\": \"Method not allowed\"}";
        }
        
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
    
    public static User getSession(String sessionId) {
        return sessions.get(sessionId);
    }
    
    public static void removeSession(String sessionId) {
        sessions.remove(sessionId);
    }
}
