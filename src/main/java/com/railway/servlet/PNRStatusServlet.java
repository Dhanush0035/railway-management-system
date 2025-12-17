package com.railway.servlet;

import com.railway.model.Booking;
import com.railway.service.BookingService;
import com.railway.RailwayApp;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.util.Map;

public class PNRStatusServlet implements HttpHandler {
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
            
            String pnr = params.get("pnr");
            
            if (pnr == null || pnr.isEmpty()) {
                statusCode = 400;
                response = "{\"success\": false, \"message\": \"PNR is required\"}";
            } else {
                Booking booking = bookingService.getBookingByPNR(pnr);
                
                if (booking != null) {
                    StringBuilder sb = new StringBuilder("{\"success\": true, \"booking\": {");
                    sb.append("\"pnr\":\"").append(booking.getPnr()).append("\",");
                    sb.append("\"trainName\":\"").append(escapeJson(booking.getTrainName())).append("\",");
                    sb.append("\"trainNumber\":\"").append(booking.getTrainNumber()).append("\",");
                    sb.append("\"source\":\"").append(escapeJson(booking.getSource())).append("\",");
                    sb.append("\"destination\":\"").append(escapeJson(booking.getDestination())).append("\",");
                    sb.append("\"passengerName\":\"").append(escapeJson(booking.getPassengerName())).append("\",");
                    sb.append("\"passengerAge\":").append(booking.getPassengerAge()).append(",");
                    sb.append("\"passengerGender\":\"").append(booking.getPassengerGender()).append("\",");
                    sb.append("\"classType\":\"").append(booking.getClassType()).append("\",");
                    sb.append("\"seatNumber\":\"").append(booking.getSeatNumber() != null ? booking.getSeatNumber() : "").append("\",");
                    sb.append("\"status\":\"").append(booking.getStatus()).append("\",");
                    sb.append("\"fare\":").append(booking.getFare()).append(",");
                    sb.append("\"journeyDate\":\"").append(booking.getJourneyDate()).append("\"");
                    sb.append("}}");
                    response = sb.toString();
                } else {
                    statusCode = 404;
                    response = "{\"success\": false, \"message\": \"No booking found with this PNR\"}";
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
    
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
