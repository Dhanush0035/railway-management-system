package com.railway.servlet;

import com.railway.model.Booking;
import com.railway.model.User;
import com.railway.service.BookingService;
import com.railway.RailwayApp;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.util.List;
import java.util.Map;

public class MyBookingsServlet implements HttpHandler {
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
            
            String sessionId = params.get("sessionId");
            User user = LoginServlet.getSession(sessionId);
            
            if (user == null) {
                statusCode = 401;
                response = "{\"success\": false, \"message\": \"Please login to view bookings\"}";
            } else {
                List<Booking> bookings = bookingService.getUserBookings(user.getUserId());
                
                StringBuilder sb = new StringBuilder("{\"success\": true, \"bookings\": [");
                for (int i = 0; i < bookings.size(); i++) {
                    Booking b = bookings.get(i);
                    if (i > 0) sb.append(",");
                    sb.append("{");
                    sb.append("\"bookingId\":").append(b.getBookingId()).append(",");
                    sb.append("\"pnr\":\"").append(b.getPnr()).append("\",");
                    sb.append("\"trainName\":\"").append(escapeJson(b.getTrainName())).append("\",");
                    sb.append("\"trainNumber\":\"").append(b.getTrainNumber()).append("\",");
                    sb.append("\"source\":\"").append(escapeJson(b.getSource())).append("\",");
                    sb.append("\"destination\":\"").append(escapeJson(b.getDestination())).append("\",");
                    sb.append("\"passengerName\":\"").append(escapeJson(b.getPassengerName())).append("\",");
                    sb.append("\"passengerAge\":").append(b.getPassengerAge()).append(",");
                    sb.append("\"classType\":\"").append(b.getClassType()).append("\",");
                    sb.append("\"seatNumber\":\"").append(b.getSeatNumber() != null ? b.getSeatNumber() : "").append("\",");
                    sb.append("\"status\":\"").append(b.getStatus()).append("\",");
                    sb.append("\"fare\":").append(b.getFare()).append(",");
                    sb.append("\"journeyDate\":\"").append(b.getJourneyDate()).append("\"");
                    sb.append("}");
                }
                sb.append("]}");
                response = sb.toString();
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
    
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
