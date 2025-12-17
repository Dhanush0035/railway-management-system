package com.railway.servlet;

import com.railway.model.User;
import com.railway.service.BookingService;
import com.railway.RailwayApp;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.util.Map;

public class CancelServlet implements HttpHandler {
    private BookingService bookingService = new BookingService();
    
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
            
            String sessionId = params.get("sessionId");
            User user = LoginServlet.getSession(sessionId);
            
            if (user == null) {
                statusCode = 401;
                response = "{\"success\": false, \"message\": \"Please login to cancel tickets\"}";
            } else {
                String pnr = params.get("pnr");
                
                if (pnr == null || pnr.isEmpty()) {
                    statusCode = 400;
                    response = "{\"success\": false, \"message\": \"PNR is required\"}";
                } else {
                    boolean cancelled = bookingService.cancelTicket(pnr, user.getUserId());
                    
                    if (cancelled) {
                        response = "{\"success\": true, \"message\": \"Ticket cancelled successfully. Refund will be processed.\"}";
                    } else {
                        statusCode = 400;
                        response = "{\"success\": false, \"message\": \"Cancellation failed. Invalid PNR or already cancelled.\"}";
                    }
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
