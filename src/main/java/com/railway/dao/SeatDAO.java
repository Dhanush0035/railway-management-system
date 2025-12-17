package com.railway.dao;

import com.railway.model.Seat;
import com.railway.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SeatDAO {
    
    public Seat getAvailableSeat(int trainId, String classType, String journeyDate) {
        String sql = "SELECT s.* FROM seats s " +
                     "WHERE s.train_id = ? AND s.class_type = ? AND s.status = 'AVAILABLE' " +
                     "AND s.seat_number NOT IN (" +
                     "  SELECT b.seat_number FROM bookings b " +
                     "  WHERE b.train_id = ? AND b.journey_date = ? " +
                     "  AND b.status = 'CONFIRMED' AND b.seat_number IS NOT NULL " +
                     "  AND b.seat_number NOT LIKE 'RAC%' AND b.seat_number NOT LIKE 'WL%'" +
                     ") " +
                     "ORDER BY s.seat_number LIMIT 1";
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
                return mapResultSetToSeat(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting available seat: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return null;
    }
    
    public List<Seat> getSeatsByTrain(int trainId) {
        List<Seat> seats = new ArrayList<>();
        String sql = "SELECT * FROM seats WHERE train_id = ? ORDER BY class_type, seat_number";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, trainId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                seats.add(mapResultSetToSeat(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting seats: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return seats;
    }
    
    public int countAvailableSeats(int trainId, String classType, String journeyDate) {
        String sql = "SELECT COUNT(*) FROM seats s " +
                     "WHERE s.train_id = ? AND s.class_type = ? AND s.status = 'AVAILABLE' " +
                     "AND s.seat_number NOT IN (" +
                     "  SELECT b.seat_number FROM bookings b " +
                     "  WHERE b.train_id = ? AND b.journey_date = ? " +
                     "  AND b.status = 'CONFIRMED' AND b.seat_number IS NOT NULL " +
                     "  AND b.seat_number NOT LIKE 'RAC%' AND b.seat_number NOT LIKE 'WL%'" +
                     ")";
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
            System.err.println("Error counting available seats: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return 0;
    }
    
    public boolean updateSeatStatus(int seatId, String status) {
        String sql = "UPDATE seats SET status = ? WHERE seat_id = ?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setInt(2, seatId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating seat status: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return false;
    }
    
    public Seat getSeatByNumber(int trainId, String seatNumber) {
        String sql = "SELECT * FROM seats WHERE train_id = ? AND seat_number = ?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, trainId);
            pstmt.setString(2, seatNumber);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToSeat(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting seat: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return null;
    }
    
    private Seat mapResultSetToSeat(ResultSet rs) throws SQLException {
        Seat seat = new Seat();
        seat.setSeatId(rs.getInt("seat_id"));
        seat.setTrainId(rs.getInt("train_id"));
        seat.setSeatNumber(rs.getString("seat_number"));
        seat.setClassType(rs.getString("class_type"));
        seat.setStatus(rs.getString("status"));
        return seat;
    }
}
