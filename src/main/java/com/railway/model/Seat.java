package com.railway.model;

import java.io.Serializable;

public class Seat implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int seatId;
    private int trainId;
    private String seatNumber;
    private String classType;
    private String status;
    
    public static final String STATUS_AVAILABLE = "AVAILABLE";
    public static final String STATUS_BOOKED = "BOOKED";
    public static final String STATUS_RAC = "RAC";
    
    public static final String CLASS_AC = "AC";
    public static final String CLASS_SLEEPER = "SLEEPER";
    public static final String CLASS_GENERAL = "GENERAL";
    
    public Seat() {}
    
    public Seat(int trainId, String seatNumber, String classType, String status) {
        this.trainId = trainId;
        this.seatNumber = seatNumber;
        this.classType = classType;
        this.status = status;
    }
    
    public Seat(int seatId, int trainId, String seatNumber, String classType, String status) {
        this.seatId = seatId;
        this.trainId = trainId;
        this.seatNumber = seatNumber;
        this.classType = classType;
        this.status = status;
    }
    
    public int getSeatId() { return seatId; }
    public void setSeatId(int seatId) { this.seatId = seatId; }
    
    public int getTrainId() { return trainId; }
    public void setTrainId(int trainId) { this.trainId = trainId; }
    
    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    
    public String getClassType() { return classType; }
    public void setClassType(String classType) { this.classType = classType; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public boolean isAvailable() {
        return STATUS_AVAILABLE.equals(this.status);
    }
    
    @Override
    public String toString() {
        return "Seat{seatId=" + seatId + ", trainId=" + trainId + ", seatNumber='" + seatNumber + 
               "', classType='" + classType + "', status='" + status + "'}";
    }
}
