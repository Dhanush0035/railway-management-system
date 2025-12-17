package com.railway.model;

import java.io.Serializable;

public class Train implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int trainId;
    private String trainNumber;
    private String trainName;
    private String source;
    private String destination;
    private String departureTime;
    private String arrivalTime;
    private int totalSeats;
    private int sleeperSeats;
    private int acSeats;
    private int generalSeats;
    private double sleeperFare;
    private double acFare;
    private double generalFare;
    
    public Train() {}
    
    public Train(String trainNumber, String trainName, String source, String destination,
                 String departureTime, String arrivalTime, int sleeperSeats, int acSeats, 
                 int generalSeats, double sleeperFare, double acFare, double generalFare) {
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.sleeperSeats = sleeperSeats;
        this.acSeats = acSeats;
        this.generalSeats = generalSeats;
        this.totalSeats = sleeperSeats + acSeats + generalSeats;
        this.sleeperFare = sleeperFare;
        this.acFare = acFare;
        this.generalFare = generalFare;
    }
    
    public int getTrainId() { return trainId; }
    public void setTrainId(int trainId) { this.trainId = trainId; }
    
    public String getTrainNumber() { return trainNumber; }
    public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }
    
    public String getTrainName() { return trainName; }
    public void setTrainName(String trainName) { this.trainName = trainName; }
    
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    
    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }
    
    public String getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }
    
    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }
    
    public int getSleeperSeats() { return sleeperSeats; }
    public void setSleeperSeats(int sleeperSeats) { this.sleeperSeats = sleeperSeats; }
    
    public int getAcSeats() { return acSeats; }
    public void setAcSeats(int acSeats) { this.acSeats = acSeats; }
    
    public int getGeneralSeats() { return generalSeats; }
    public void setGeneralSeats(int generalSeats) { this.generalSeats = generalSeats; }
    
    public double getSleeperFare() { return sleeperFare; }
    public void setSleeperFare(double sleeperFare) { this.sleeperFare = sleeperFare; }
    
    public double getAcFare() { return acFare; }
    public void setAcFare(double acFare) { this.acFare = acFare; }
    
    public double getGeneralFare() { return generalFare; }
    public void setGeneralFare(double generalFare) { this.generalFare = generalFare; }
    
    public double getFareByClass(String classType) {
        switch (classType.toUpperCase()) {
            case "AC": return acFare;
            case "SLEEPER": return sleeperFare;
            case "GENERAL": return generalFare;
            default: return generalFare;
        }
    }
    
    @Override
    public String toString() {
        return "Train{trainId=" + trainId + ", trainNumber='" + trainNumber + "', trainName='" + trainName + 
               "', source='" + source + "', destination='" + destination + "'}";
    }
}
