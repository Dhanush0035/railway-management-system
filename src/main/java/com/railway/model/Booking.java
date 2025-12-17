package com.railway.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int bookingId;
    private String pnr;
    private int userId;
    private int trainId;
    private String passengerName;
    private int passengerAge;
    private String passengerGender;
    private String classType;
    private String seatNumber;
    private String status;
    private double fare;
    private Timestamp bookingDate;
    private String journeyDate;
    
    private String trainName;
    private String trainNumber;
    private String source;
    private String destination;
    
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_RAC = "RAC";
    public static final String STATUS_WAITING = "WAITING";
    public static final String STATUS_CANCELLED = "CANCELLED";
    
    public Booking() {}
    
    public Booking(int userId, int trainId, String passengerName, int passengerAge, 
                   String passengerGender, String classType, String journeyDate) {
        this.userId = userId;
        this.trainId = trainId;
        this.passengerName = passengerName;
        this.passengerAge = passengerAge;
        this.passengerGender = passengerGender;
        this.classType = classType;
        this.journeyDate = journeyDate;
        this.status = STATUS_WAITING;
    }
    
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    
    public String getPnr() { return pnr; }
    public void setPnr(String pnr) { this.pnr = pnr; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public int getTrainId() { return trainId; }
    public void setTrainId(int trainId) { this.trainId = trainId; }
    
    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }
    
    public int getPassengerAge() { return passengerAge; }
    public void setPassengerAge(int passengerAge) { this.passengerAge = passengerAge; }
    
    public String getPassengerGender() { return passengerGender; }
    public void setPassengerGender(String passengerGender) { this.passengerGender = passengerGender; }
    
    public String getClassType() { return classType; }
    public void setClassType(String classType) { this.classType = classType; }
    
    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public double getFare() { return fare; }
    public void setFare(double fare) { this.fare = fare; }
    
    public Timestamp getBookingDate() { return bookingDate; }
    public void setBookingDate(Timestamp bookingDate) { this.bookingDate = bookingDate; }
    
    public String getJourneyDate() { return journeyDate; }
    public void setJourneyDate(String journeyDate) { this.journeyDate = journeyDate; }
    
    public String getTrainName() { return trainName; }
    public void setTrainName(String trainName) { this.trainName = trainName; }
    
    public String getTrainNumber() { return trainNumber; }
    public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }
    
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    
    public boolean isConfirmed() { return STATUS_CONFIRMED.equals(this.status); }
    public boolean isRac() { return STATUS_RAC.equals(this.status); }
    public boolean isWaiting() { return STATUS_WAITING.equals(this.status); }
    public boolean isCancelled() { return STATUS_CANCELLED.equals(this.status); }
    
    @Override
    public String toString() {
        return "Booking{bookingId=" + bookingId + ", pnr='" + pnr + "', passengerName='" + passengerName + 
               "', status='" + status + "', seatNumber='" + seatNumber + "'}";
    }
}
