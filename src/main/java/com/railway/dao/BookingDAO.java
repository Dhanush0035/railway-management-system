package com.railway.dao;

import com.railway.model.Booking;
import com.railway.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BookingDAO {
    
    public String generatePNR() {
        return "PNR" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    public int createBooking(Booking booking) {
        String sql = "INSERT INTO bookings (pnr, user_id, train_id, passenger_name, passenger_age, " +
                     "passenger_gender, class_type, seat_number, status, fare, journey_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING booking_id";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, booking.getPnr());
            pstmt.setInt(2, booking.getUserId());
            pstmt.setInt(3, booking.getTrainId());
            pstmt.setString(4, booking.getPassengerName());
            pstmt.setInt(5, booking.getPassengerAge());
            pstmt.setString(6, booking.getPassengerGender());
            pstmt.setString(7, booking.getClassType());
            pstmt.setString(8, booking.getSeatNumber());
            pstmt.setString(9, booking.getStatus());
            pstmt.setDouble(10, booking.getFare());
            pstmt.setString(11, booking.getJourneyDate());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error creating booking: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return -1;
    }
    
    public Booking getBookingByPNR(String pnr) {
        String sql = "SELECT b.*, t.train_name, t.train_number, t.source, t.destination " +
                     "FROM bookings b JOIN trains t ON b.train_id = t.train_id WHERE b.pnr = ?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, pnr);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToBooking(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting booking: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return null;
    }
    
    public List<Booking> getBookingsByUserId(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.*, t.train_name, t.train_number, t.source, t.destination " +
                     "FROM bookings b JOIN trains t ON b.train_id = t.train_id " +
                     "WHERE b.user_id = ? ORDER BY b.booking_date DESC";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting user bookings: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return bookings;
    }
    
    public boolean updateBookingStatus(int bookingId, String status, String seatNumber) {
        String sql = "UPDATE bookings SET status = ?, seat_number = ? WHERE booking_id = ?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setString(2, seatNumber);
            pstmt.setInt(3, bookingId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating booking: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return false;
    }
    
    public boolean cancelBooking(int bookingId) {
        String sql = "UPDATE bookings SET status = 'CANCELLED', seat_number = NULL WHERE booking_id = ?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, bookingId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error cancelling booking: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return false;
    }
    
    public List<Booking> getRACBookings(int trainId, String classType, String journeyDate) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.*, t.train_name, t.train_number, t.source, t.destination " +
                     "FROM bookings b JOIN trains t ON b.train_id = t.train_id " +
                     "WHERE b.train_id = ? AND b.class_type = ? AND b.journey_date = ? " +
                     "AND b.status = 'RAC' ORDER BY b.booking_date ASC";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, trainId);
            pstmt.setString(2, classType);
            pstmt.setString(3, journeyDate);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting RAC bookings: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return bookings;
    }
    
    public List<Booking> getWaitingListBookings(int trainId, String classType, String journeyDate) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.*, t.train_name, t.train_number, t.source, t.destination " +
                     "FROM bookings b JOIN trains t ON b.train_id = t.train_id " +
                     "WHERE b.train_id = ? AND b.class_type = ? AND b.journey_date = ? " +
                     "AND b.status = 'WAITING' ORDER BY b.booking_date ASC";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, trainId);
            pstmt.setString(2, classType);
            pstmt.setString(3, journeyDate);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting waiting list: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return bookings;
    }
    
    public int countRACBookings(int trainId, String classType, String journeyDate) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE train_id = ? AND class_type = ? " +
                     "AND journey_date = ? AND status = 'RAC'";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, trainId);
            pstmt.setString(2, classType);
            pstmt.setString(3, journeyDate);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting RAC: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return 0;
    }
    
    public int countWaitingList(int trainId, String classType, String journeyDate) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE train_id = ? AND class_type = ? " +
                     "AND journey_date = ? AND status = 'WAITING'";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConn();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, trainId);
            pstmt.setString(2, classType);
            pstmt.setString(3, journeyDate);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting waiting list: " + e.getMessage());
        } finally {
            DatabaseConnection.closeQuietly(conn);
        }
        return 0;
    }
    
    private Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingId(rs.getInt("booking_id"));
        booking.setPnr(rs.getString("pnr"));
        booking.setUserId(rs.getInt("user_id"));
        booking.setTrainId(rs.getInt("train_id"));
        booking.setPassengerName(rs.getString("passenger_name"));
        booking.setPassengerAge(rs.getInt("passenger_age"));
        booking.setPassengerGender(rs.getString("passenger_gender"));
        booking.setClassType(rs.getString("class_type"));
        booking.setSeatNumber(rs.getString("seat_number"));
        booking.setStatus(rs.getString("status"));
        booking.setFare(rs.getDouble("fare"));
        booking.setBookingDate(rs.getTimestamp("booking_date"));
        booking.setJourneyDate(rs.getString("journey_date"));
        booking.setTrainName(rs.getString("train_name"));
        booking.setTrainNumber(rs.getString("train_number"));
        booking.setSource(rs.getString("source"));
        booking.setDestination(rs.getString("destination"));
        return booking;
    }
}
