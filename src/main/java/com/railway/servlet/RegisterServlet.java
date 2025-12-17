package com.railway.servlet;

import com.railway.dao.UserDAO;
import com.railway.model.User;
import com.railway.RailwayApp;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.util.Map;

public class RegisterServlet implements HttpHandler {
    private UserDAO userDAO = new UserDAO();
    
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
            String name = params.get("name");
            String email = params.get("email");
            String password = params.get("password");
            String phone = params.get("phone");
            
            if (name == null || email == null || password == null) {
                statusCode = 400;
                response = "{\"success\": false, \"message\": \"All fields are required\"}";
            } else if (userDAO.isEmailExists(email)) {
                statusCode = 400;
                response = "{\"success\": false, \"message\": \"Email already registered\"}";
            } else {
                User user = new User(name, email, password, phone);
                boolean success = userDAO.registerUser(user);
                
                if (success) {
                    response = "{\"success\": true, \"message\": \"Registration successful! Please login.\"}";
                } else {
                    statusCode = 500;
                    response = "{\"success\": false, \"message\": \"Registration failed. Please try again.\"}";
                }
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
}
