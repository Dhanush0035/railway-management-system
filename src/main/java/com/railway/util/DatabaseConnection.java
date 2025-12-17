package com.railway.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static String jdbcUrl;
    private static String user;
    private static String password;
    private static boolean initialized = false;
    
    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL JDBC Driver not found: " + e.getMessage());
        }
    }
    
    private static void initialize() {
        if (!initialized) {
            String host = System.getenv("PGHOST");
            String port = System.getenv("PGPORT");
            String database = System.getenv("PGDATABASE");
            user = System.getenv("PGUSER");
            password = System.getenv("PGPASSWORD");
            
            if (host != null && port != null && database != null) {
                jdbcUrl = "jdbc:postgresql://" + host + ":" + port + "/" + database;
                initialized = true;
                System.out.println("Database configuration initialized.");
            } else {
                System.err.println("Database environment variables not set");
            }
        }
    }
    
    public static Connection getConn() {
        initialize();
        try {
            if (jdbcUrl != null) {
                Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
                return conn;
            }
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
        }
        return null;
    }
    
    public static void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                // ignore
            }
        }
    }
}
