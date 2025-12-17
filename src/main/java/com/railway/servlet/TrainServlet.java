package com.railway.servlet;

import com.railway.dao.TrainDAO;
import com.railway.model.Train;
import com.railway.RailwayApp;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.util.List;
import java.util.Map;

public class TrainServlet implements HttpHandler {
    private TrainDAO trainDAO = new TrainDAO();
    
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
        
        if ("GET".equals(exchange.getRequestMethod())) {
            String query = exchange.getRequestURI().getQuery();
            Map<String, String> params = RailwayApp.parseQuery(query);
            
            String source = params.get("source");
            String destination = params.get("destination");
            
            List<Train> trains;
            if (source != null && destination != null && !source.isEmpty() && !destination.isEmpty()) {
                trains = trainDAO.searchTrains(source, destination);
            } else {
                trains = trainDAO.getAllTrains();
            }
            
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < trains.size(); i++) {
                Train t = trains.get(i);
                if (i > 0) sb.append(",");
                sb.append("{");
                sb.append("\"trainId\":").append(t.getTrainId()).append(",");
                sb.append("\"trainNumber\":\"").append(t.getTrainNumber()).append("\",");
                sb.append("\"trainName\":\"").append(t.getTrainName()).append("\",");
                sb.append("\"source\":\"").append(t.getSource()).append("\",");
                sb.append("\"destination\":\"").append(t.getDestination()).append("\",");
                sb.append("\"departureTime\":\"").append(t.getDepartureTime()).append("\",");
                sb.append("\"arrivalTime\":\"").append(t.getArrivalTime()).append("\",");
                sb.append("\"sleeperSeats\":").append(t.getSleeperSeats()).append(",");
                sb.append("\"acSeats\":").append(t.getAcSeats()).append(",");
                sb.append("\"generalSeats\":").append(t.getGeneralSeats()).append(",");
                sb.append("\"sleeperFare\":").append(t.getSleeperFare()).append(",");
                sb.append("\"acFare\":").append(t.getAcFare()).append(",");
                sb.append("\"generalFare\":").append(t.getGeneralFare());
                sb.append("}");
            }
            sb.append("]");
            response = sb.toString();
        } else {
            response = "{\"error\": \"Method not allowed\"}";
        }
        
        exchange.sendResponseHeaders(200, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}
