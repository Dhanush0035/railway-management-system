package com.railway.servlet;

import com.railway.model.Booking;
import com.railway.model.User;
import com.railway.service.BookingService;
import com.railway.RailwayApp;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.util.Map;

public class BookingServlet implements HttpHandler {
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
                response = "{\"success\": false, \"message\": \"Please login to book tickets\"}";
            } else {
                try {
                    int trainId = Integer.parseInt(params.get("trainId"));
                    String passengerName = params.get("passengerName");
                    int passengerAge = Integer.parseInt(params.get("passengerAge"));
                    String passengerGender = params.get("passengerGender");
                    String classType = params.get("classType");
                    String journeyDate = params.get("journeyDate");
                    
                    Booking booking = bookingService.bookTicket(user.getUserId(), trainId, passengerName, 
                                                                passengerAge, passengerGender, classType, journeyDate);
                    
                    if (booking != null) {
                        response = "{\"success\": true, \"message\": \"Booking successful!\", " +
                                  "\"pnr\": \"" + booking.getPnr() + "\", " +
                                  "\"status\": \"" + booking.getStatus() + "\", " +
                                  "\"seatNumber\": \"" + booking.getSeatNumber() + "\", " +
                                  "\"fare\": " + booking.getFare() + "}";
                    } else {
                        statusCode = 400;
                        response = "{\"success\": false, \"message\": \"Booking failed. No seats available.\"}";
                    }
                } catch (NumberFormatException e) {
                    statusCode = 400;
                    response = "{\"success\": false, \"message\": \"Invalid input data\"}";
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
