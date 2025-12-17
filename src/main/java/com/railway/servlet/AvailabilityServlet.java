package com.railway.servlet;

import com.railway.service.BookingService;
import com.railway.RailwayApp;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.util.Map;

public class AvailabilityServlet implements HttpHandler {
    private BookingService bookingService = new BookingService();
    
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        
        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(200, -1);
            return;
        }
        
        String response;
        int statusCode = 200;
        
        if ("GET".equals(exchange.getRequestMethod())) {
            String query = exchange.getRequestURI().getQuery();
            Map<String, String> params = RailwayApp.parseQuery(query);
            
            String trainIdStr = params.get("trainId");
            String classType = params.get("classType");
            String journeyDate = params.get("journeyDate");
            
            if (trainIdStr == null || classType == null || journeyDate == null) {
                statusCode = 400;
                response = "{\"success\": false, \"message\": \"trainId, classType, and journeyDate are required\"}";
            } else {
                try {
                    int trainId = Integer.parseInt(trainIdStr);
                    
                    int availableSeats = bookingService.getAvailableSeats(trainId, classType, journeyDate);
                    int racRemaining = bookingService.getRemainingRAC(trainId, classType, journeyDate);
                    int waitingRemaining = bookingService.getRemainingWaitingList(trainId, classType, journeyDate);
                    
                    response = "{\"success\": true, " +
                              "\"availableSeats\": " + availableSeats + ", " +
                              "\"racRemaining\": " + racRemaining + ", " +
                              "\"waitingListRemaining\": " + waitingRemaining + "}";
                } catch (NumberFormatException e) {
                    statusCode = 400;
                    response = "{\"success\": false, \"message\": \"Invalid train ID\"}";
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
