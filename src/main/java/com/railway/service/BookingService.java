package com.railway.service;

import com.railway.dao.BookingDAO;
import com.railway.dao.SeatDAO;
import com.railway.dao.TrainDAO;
import com.railway.model.Booking;
import com.railway.model.Seat;
import com.railway.model.Train;

import java.util.List;

public class BookingService {
    private BookingDAO bookingDAO;
    private SeatDAO seatDAO;
    private TrainDAO trainDAO;
    
    private static final int MAX_RAC_PER_CLASS = 10;
    private static final int MAX_WAITING_LIST = 20;
    
    public BookingService() {
        this.bookingDAO = new BookingDAO();
        this.seatDAO = new SeatDAO();
        this.trainDAO = new TrainDAO();
    }
    
    public Booking bookTicket(int userId, int trainId, String passengerName, int passengerAge,
                               String passengerGender, String classType, String journeyDate) {
        
        Train train = trainDAO.getTrainById(trainId);
        if (train == null) {
            return null;
        }
        
        Booking booking = new Booking();
        booking.setPnr(bookingDAO.generatePNR());
        booking.setUserId(userId);
        booking.setTrainId(trainId);
        booking.setPassengerName(passengerName);
        booking.setPassengerAge(passengerAge);
        booking.setPassengerGender(passengerGender);
        booking.setClassType(classType);
        booking.setJourneyDate(journeyDate);
        booking.setFare(train.getFareByClass(classType));
        
        Seat availableSeat = seatDAO.getAvailableSeat(trainId, classType, journeyDate);
        
        if (availableSeat != null) {
            booking.setStatus(Booking.STATUS_CONFIRMED);
            booking.setSeatNumber(availableSeat.getSeatNumber());
        } else {
            int racCount = bookingDAO.countRACBookings(trainId, classType, journeyDate);
            if (racCount < MAX_RAC_PER_CLASS) {
                booking.setStatus(Booking.STATUS_RAC);
                booking.setSeatNumber("RAC-" + (racCount + 1));
            } else {
                int waitingCount = bookingDAO.countWaitingList(trainId, classType, journeyDate);
                if (waitingCount < MAX_WAITING_LIST) {
                    booking.setStatus(Booking.STATUS_WAITING);
                    booking.setSeatNumber("WL-" + (waitingCount + 1));
                } else {
                    return null;
                }
            }
        }
        
        int bookingId = bookingDAO.createBooking(booking);
        if (bookingId > 0) {
            booking.setBookingId(bookingId);
            booking.setTrainName(train.getTrainName());
            booking.setTrainNumber(train.getTrainNumber());
            booking.setSource(train.getSource());
            booking.setDestination(train.getDestination());
            return booking;
        }
        
        return null;
    }
    
    public boolean cancelTicket(String pnr, int userId) {
        Booking booking = bookingDAO.getBookingByPNR(pnr);
        
        if (booking == null || booking.getUserId() != userId) {
            return false;
        }
        
        if (booking.isCancelled()) {
            return false;
        }
        
        String cancelledStatus = booking.getStatus();
        int trainId = booking.getTrainId();
        String classType = booking.getClassType();
        String journeyDate = booking.getJourneyDate();
        String seatNumber = booking.getSeatNumber();
        
        boolean cancelled = bookingDAO.cancelBooking(booking.getBookingId());
        
        if (cancelled && Booking.STATUS_CONFIRMED.equals(cancelledStatus)) {
            promotePassengers(trainId, classType, journeyDate, seatNumber);
        } else if (cancelled && Booking.STATUS_RAC.equals(cancelledStatus)) {
            promoteWaitingToRAC(trainId, classType, journeyDate);
        }
        
        return cancelled;
    }
    
    private void promotePassengers(int trainId, String classType, String journeyDate, String seatNumber) {
        List<Booking> racBookings = bookingDAO.getRACBookings(trainId, classType, journeyDate);
        
        if (!racBookings.isEmpty()) {
            Booking racBooking = racBookings.get(0);
            bookingDAO.updateBookingStatus(racBooking.getBookingId(), Booking.STATUS_CONFIRMED, seatNumber);
            
            promoteWaitingToRAC(trainId, classType, journeyDate);
        }
    }
    
    private void promoteWaitingToRAC(int trainId, String classType, String journeyDate) {
        List<Booking> waitingBookings = bookingDAO.getWaitingListBookings(trainId, classType, journeyDate);
        
        if (!waitingBookings.isEmpty()) {
            Booking waitingBooking = waitingBookings.get(0);
            int racCount = bookingDAO.countRACBookings(trainId, classType, journeyDate);
            String racSeatNumber = "RAC-" + (racCount + 1);
            bookingDAO.updateBookingStatus(waitingBooking.getBookingId(), Booking.STATUS_RAC, racSeatNumber);
        }
    }
    
    public Booking getBookingByPNR(String pnr) {
        return bookingDAO.getBookingByPNR(pnr);
    }
    
    public List<Booking> getUserBookings(int userId) {
        return bookingDAO.getBookingsByUserId(userId);
    }
    
    public int getAvailableSeats(int trainId, String classType, String journeyDate) {
        return seatDAO.countAvailableSeats(trainId, classType, journeyDate);
    }
    
    public int getRACCount(int trainId, String classType, String journeyDate) {
        return bookingDAO.countRACBookings(trainId, classType, journeyDate);
    }
    
    public int getWaitingListCount(int trainId, String classType, String journeyDate) {
        return bookingDAO.countWaitingList(trainId, classType, journeyDate);
    }
    
    public int getRemainingRAC(int trainId, String classType, String journeyDate) {
        return MAX_RAC_PER_CLASS - getRACCount(trainId, classType, journeyDate);
    }
    
    public int getRemainingWaitingList(int trainId, String classType, String journeyDate) {
        return MAX_WAITING_LIST - getWaitingListCount(trainId, classType, journeyDate);
    }
}
