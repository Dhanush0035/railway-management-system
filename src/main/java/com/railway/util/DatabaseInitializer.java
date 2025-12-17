package com.railway.util;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseInitializer {
    
    public static void initialize() {
        createTables();
        insertSampleData();
    }
    
    private static void createTables() {
        String[] createStatements = {
            "CREATE TABLE IF NOT EXISTS users (" +
            "    user_id SERIAL PRIMARY KEY," +
            "    name VARCHAR(100) NOT NULL," +
            "    email VARCHAR(100) UNIQUE NOT NULL," +
            "    password VARCHAR(255) NOT NULL," +
            "    phone VARCHAR(15)," +
            "    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")",
            
            "CREATE TABLE IF NOT EXISTS trains (" +
            "    train_id SERIAL PRIMARY KEY," +
            "    train_number VARCHAR(10) UNIQUE NOT NULL," +
            "    train_name VARCHAR(100) NOT NULL," +
            "    source VARCHAR(100) NOT NULL," +
            "    destination VARCHAR(100) NOT NULL," +
            "    departure_time VARCHAR(10)," +
            "    arrival_time VARCHAR(10)," +
            "    total_seats INTEGER DEFAULT 0," +
            "    sleeper_seats INTEGER DEFAULT 0," +
            "    ac_seats INTEGER DEFAULT 0," +
            "    general_seats INTEGER DEFAULT 0," +
            "    sleeper_fare DECIMAL(10,2) DEFAULT 0," +
            "    ac_fare DECIMAL(10,2) DEFAULT 0," +
            "    general_fare DECIMAL(10,2) DEFAULT 0" +
            ")",
            
            "CREATE TABLE IF NOT EXISTS seats (" +
            "    seat_id SERIAL PRIMARY KEY," +
            "    train_id INTEGER REFERENCES trains(train_id)," +
            "    seat_number VARCHAR(10) NOT NULL," +
            "    class_type VARCHAR(20) NOT NULL," +
            "    status VARCHAR(20) DEFAULT 'AVAILABLE'" +
            ")",
            
            "CREATE TABLE IF NOT EXISTS bookings (" +
            "    booking_id SERIAL PRIMARY KEY," +
            "    pnr VARCHAR(20) UNIQUE NOT NULL," +
            "    user_id INTEGER REFERENCES users(user_id)," +
            "    train_id INTEGER REFERENCES trains(train_id)," +
            "    passenger_name VARCHAR(100) NOT NULL," +
            "    passenger_age INTEGER," +
            "    passenger_gender VARCHAR(10)," +
            "    class_type VARCHAR(20) NOT NULL," +
            "    seat_number VARCHAR(20)," +
            "    seat_id INTEGER," +
            "    status VARCHAR(20) DEFAULT 'WAITING'," +
            "    fare DECIMAL(10,2)," +
            "    journey_date VARCHAR(20)," +
            "    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")"
        };
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            Statement stmt = conn.createStatement();
            for (String sql : createStatements) {
                stmt.execute(sql);
            }
            System.out.println("Database tables created successfully!");
        } catch (Exception e) {
            System.err.println("Error creating tables: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
    }
    
    private static void insertSampleData() {
        Connection conn = null;
        Statement stmt = null;
        try {
            conn = DatabaseConnection.getConn();
            stmt = conn.createStatement();
            
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM trains");
            boolean hasData = false;
            if (rs.next()) {
                hasData = rs.getInt(1) > 0;
            }
            rs.close();
            
            if (hasData) {
                System.out.println("Sample data already exists.");
                return;
            }
            
            String[] trainInserts = {
                "INSERT INTO trains (train_number, train_name, source, destination, departure_time, arrival_time, total_seats, sleeper_seats, ac_seats, general_seats, sleeper_fare, ac_fare, general_fare) VALUES " +
                "('12301', 'Rajdhani Express', 'New Delhi', 'Mumbai Central', '16:55', '08:35', 60, 30, 15, 15, 1500.00, 2500.00, 800.00)",
                
                "INSERT INTO trains (train_number, train_name, source, destination, departure_time, arrival_time, total_seats, sleeper_seats, ac_seats, general_seats, sleeper_fare, ac_fare, general_fare) VALUES " +
                "('12951', 'Mumbai Rajdhani', 'Mumbai Central', 'New Delhi', '17:00', '08:35', 60, 30, 15, 15, 1500.00, 2500.00, 800.00)",
                
                "INSERT INTO trains (train_number, train_name, source, destination, departure_time, arrival_time, total_seats, sleeper_seats, ac_seats, general_seats, sleeper_fare, ac_fare, general_fare) VALUES " +
                "('12259', 'Duronto Express', 'New Delhi', 'Mumbai Central', '23:00', '16:10', 50, 25, 15, 10, 1400.00, 2300.00, 750.00)",
                
                "INSERT INTO trains (train_number, train_name, source, destination, departure_time, arrival_time, total_seats, sleeper_seats, ac_seats, general_seats, sleeper_fare, ac_fare, general_fare) VALUES " +
                "('12002', 'Shatabdi Express', 'New Delhi', 'Bhopal', '06:15', '13:50', 40, 20, 10, 10, 800.00, 1500.00, 500.00)",
                
                "INSERT INTO trains (train_number, train_name, source, destination, departure_time, arrival_time, total_seats, sleeper_seats, ac_seats, general_seats, sleeper_fare, ac_fare, general_fare) VALUES " +
                "('12627', 'Karnataka Express', 'New Delhi', 'Bangalore', '21:20', '06:10', 70, 35, 20, 15, 1200.00, 2000.00, 700.00)"
            };
            
            for (String sql : trainInserts) {
                stmt.execute(sql);
            }
            
            rs = stmt.executeQuery("SELECT train_id, sleeper_seats, ac_seats, general_seats FROM trains");
            java.util.List<int[]> trainData = new java.util.ArrayList<>();
            while (rs.next()) {
                trainData.add(new int[]{
                    rs.getInt("train_id"),
                    rs.getInt("sleeper_seats"),
                    rs.getInt("ac_seats"),
                    rs.getInt("general_seats")
                });
            }
            rs.close();
            
            for (int[] train : trainData) {
                int trainId = train[0];
                int sleeperSeats = train[1];
                int acSeats = train[2];
                int generalSeats = train[3];
                
                for (int i = 1; i <= sleeperSeats; i++) {
                    stmt.execute("INSERT INTO seats (train_id, seat_number, class_type, status) VALUES (" + 
                                trainId + ", 'SL-" + i + "', 'SLEEPER', 'AVAILABLE')");
                }
                
                for (int i = 1; i <= acSeats; i++) {
                    stmt.execute("INSERT INTO seats (train_id, seat_number, class_type, status) VALUES (" + 
                                trainId + ", 'AC-" + i + "', 'AC', 'AVAILABLE')");
                }
                
                for (int i = 1; i <= generalSeats; i++) {
                    stmt.execute("INSERT INTO seats (train_id, seat_number, class_type, status) VALUES (" + 
                                trainId + ", 'GN-" + i + "', 'GENERAL', 'AVAILABLE')");
                }
            }
            
            System.out.println("Sample data inserted successfully!");
        } catch (SQLException e) {
            System.err.println("Error inserting sample data: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
    }
}
