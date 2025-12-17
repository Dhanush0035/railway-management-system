package com.railway.dao;

import com.railway.model.Train;
import com.railway.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrainDAO {
    
    public List<Train> getAllTrains() {
        List<Train> trains = new ArrayList<>();
        String sql = "SELECT * FROM trains ORDER BY train_name";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                trains.add(mapResultSetToTrain(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting trains: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return trains;
    }
    
    public Train getTrainById(int trainId) {
        String sql = "SELECT * FROM trains WHERE train_id = ?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, trainId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToTrain(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting train: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return null;
    }
    
    public List<Train> searchTrains(String source, String destination) {
        List<Train> trains = new ArrayList<>();
        String sql = "SELECT * FROM trains WHERE LOWER(source) LIKE LOWER(?) AND LOWER(destination) LIKE LOWER(?)";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + source + "%");
            pstmt.setString(2, "%" + destination + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                trains.add(mapResultSetToTrain(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error searching trains: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return trains;
    }
    
    public int getAvailableSeats(int trainId, String classType, String journeyDate) {
        String sql = "SELECT COUNT(*) FROM seats s " +
                     "WHERE s.train_id = ? AND s.class_type = ? AND s.status = 'AVAILABLE' " +
                     "AND s.seat_id NOT IN (SELECT b.seat_id FROM bookings b WHERE b.train_id = ? " +
                     "AND b.journey_date = ? AND b.status = 'CONFIRMED' AND b.seat_id IS NOT NULL)";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, trainId);
            pstmt.setString(2, classType);
            pstmt.setInt(3, trainId);
            pstmt.setString(4, journeyDate);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting available seats: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return 0;
    }
    
    private Train mapResultSetToTrain(ResultSet rs) throws SQLException {
        Train train = new Train();
        train.setTrainId(rs.getInt("train_id"));
        train.setTrainNumber(rs.getString("train_number"));
        train.setTrainName(rs.getString("train_name"));
        train.setSource(rs.getString("source"));
        train.setDestination(rs.getString("destination"));
        train.setDepartureTime(rs.getString("departure_time"));
        train.setArrivalTime(rs.getString("arrival_time"));
        train.setTotalSeats(rs.getInt("total_seats"));
        train.setSleeperSeats(rs.getInt("sleeper_seats"));
        train.setAcSeats(rs.getInt("ac_seats"));
        train.setGeneralSeats(rs.getInt("general_seats"));
        train.setSleeperFare(rs.getDouble("sleeper_fare"));
        train.setAcFare(rs.getDouble("ac_fare"));
        train.setGeneralFare(rs.getDouble("general_fare"));
        return train;
    }
}
