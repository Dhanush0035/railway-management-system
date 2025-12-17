package com.railway;

import com.railway.util.DatabaseInitializer;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import com.railway.servlet.*;

public class RailwayApp {
    private static final int PORT = 5000;
    
    public static void main(String[] args) throws IOException {
        System.out.println("Initializing Railway Ticket Booking System...");
        
        DatabaseInitializer.initialize();
        
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", PORT), 0);
        
        server.createContext("/", new StaticFileHandler());
        server.createContext("/css/", new StaticFileHandler());
        server.createContext("/api/login", new LoginServlet());
        server.createContext("/api/register", new RegisterServlet());
        server.createContext("/api/logout", new LogoutServlet());
        server.createContext("/api/trains", new TrainServlet());
        server.createContext("/api/book", new BookingServlet());
        server.createContext("/api/cancel", new CancelServlet());
        server.createContext("/api/bookings", new MyBookingsServlet());
        server.createContext("/api/pnr", new PNRStatusServlet());
        server.createContext("/api/availability", new AvailabilityServlet());
        
        server.setExecutor(null);
        server.start();
        
        System.out.println("Railway Ticket Booking System started on port " + PORT);
        System.out.println("Access the application at: http://0.0.0.0:" + PORT);
    }
    
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            
            if (path.equals("/")) {
                path = "/index.html";
            }
            
            String basePath = "src/main/webapp";
            Path filePath = Paths.get(basePath + path);
            
            exchange.getResponseHeaders().add("Cache-Control", "no-cache, no-store, must-revalidate");
            exchange.getResponseHeaders().add("Pragma", "no-cache");
            exchange.getResponseHeaders().add("Expires", "0");
            
            if (Files.exists(filePath)) {
                byte[] content = Files.readAllBytes(filePath);
                String contentType = getContentType(path);
                exchange.getResponseHeaders().add("Content-Type", contentType);
                exchange.sendResponseHeaders(200, content.length);
                OutputStream os = exchange.getResponseBody();
                os.write(content);
                os.close();
            } else {
                String response = "404 Not Found";
                exchange.sendResponseHeaders(404, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
        
        private String getContentType(String path) {
            if (path.endsWith(".html")) return "text/html";
            if (path.endsWith(".css")) return "text/css";
            if (path.endsWith(".js")) return "application/javascript";
            if (path.endsWith(".json")) return "application/json";
            if (path.endsWith(".png")) return "image/png";
            if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
            return "text/plain";
        }
    }
    
    public static Map<String, String> parseQuery(String query) {
        Map<String, String> params = new HashMap<>();
        if (query != null && !query.isEmpty()) {
            for (String param : query.split("&")) {
                String[] pair = param.split("=");
                if (pair.length == 2) {
                    params.put(pair[0], java.net.URLDecoder.decode(pair[1], java.nio.charset.StandardCharsets.UTF_8));
                }
            }
        }
        return params;
    }
    
    public static Map<String, String> parseFormData(InputStream is) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return parseQuery(sb.toString());
    }
}
