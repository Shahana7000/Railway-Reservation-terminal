package com.shahana.railway.model;

import com.shahana.railway.enums.TrainType;
import com.shahana.railway.util.DateUtil;
import com.shahana.railway.util.RailwayConstants;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Train {

    private String trainId;
    private String trainNumber;
    private String trainName;
    private TrainType trainType;
    private Station source;
    private Station destination;
    private Route route;
    private LocalTime departureTime;
    private LocalTime arrivalTime;
    private int totalSeats;
    private int availableSeats;
    private double fare;
    private List<Coach> coaches;

    public Train() {
        this.coaches = new ArrayList<>();
    }

    public Train(
            String trainId,
            String trainNumber,
            String trainName,
            TrainType trainType,
            Station source,
            Station destination,
            LocalTime departureTime,
            LocalTime arrivalTime,
            int totalSeats,
            double fare) {
        this.trainId = trainId;
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.trainType = trainType;
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
        this.fare = fare;
        this.coaches = new ArrayList<>();
    }

    public Train(
            String trainId,
            String trainNumber,
            String trainName,
            TrainType trainType,
            Route route,
            LocalTime departureTime,
            LocalTime arrivalTime,
            int totalSeats,
            double fare) {
        this(
                trainId,
                trainNumber,
                trainName,
                trainType,
                route != null ? route.getSource() : null,
                route != null ? route.getDestination() : null,
                departureTime,
                arrivalTime,
                totalSeats,
                fare);
        this.route = route;
    }

    public String getTrainId() {
        return trainId;
    }

    public void setTrainId(String trainId) {
        this.trainId = trainId;
    }

    public String getTrainNumber() {
        return trainNumber;
    }

    public void setTrainNumber(String trainNumber) {
        this.trainNumber = trainNumber;
    }

    public String getTrainName() {
        return trainName;
    }

    public void setTrainName(String trainName) {
        this.trainName = trainName;
    }

    public TrainType getTrainType() {
        return trainType;
    }

    public void setTrainType(TrainType trainType) {
        this.trainType = trainType;
    }

    public Station getSource() {
        return source;
    }

    public void setSource(Station source) {
        this.source = source;
    }

    public Station getDestination() {
        return destination;
    }

    public void setDestination(Station destination) {
        this.destination = destination;
    }

    public Route getRoute() {
        return route;
    }

    public void setRoute(Route route) {
        this.route = route;
        if (route != null) {
            this.source = route.getSource();
            this.destination = route.getDestination();
        }
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalTime departureTime) {
        this.departureTime = departureTime;
    }

    public LocalTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }

    public double getFare() {
        return fare;
    }

    public void setFare(double fare) {
        this.fare = fare;
    }

    public List<Coach> getCoaches() {
        return Collections.unmodifiableList(coaches);
    }

    public void setCoaches(List<Coach> coaches) {
        this.coaches = coaches == null ? new ArrayList<>() : new ArrayList<>(coaches);
    }

    public void addCoach(Coach coach) {
        if (coach != null && !coaches.contains(coach)) {
            coaches.add(coach);
            coach.setTrainNumber(this.trainNumber);
        }
    }

    public void recalculateSeatCounts() {
        int total = 0;
        int available = 0;
        for (Coach coach : coaches) {
            total += coach.getTotalSeats();
            available += coach.getAvailableSeats();
        }
        this.totalSeats = total;
        this.availableSeats = available;
    }

    public double getDistanceKm() {
        return route != null ? route.getDistanceKm() : 0.0;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Train)) {
            return false;
        }
        Train other = (Train) obj;
        return Objects.equals(trainNumber, other.trainNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(trainNumber);
    }

    @Override
    public String toString() {
        String from = source != null ? source.getStationCode() : "N/A";
        String to = destination != null ? destination.getStationCode() : "N/A";
        return "Train{"
                + "number='" + trainNumber + '\''
                + ", name='" + trainName + '\''
                + ", type=" + trainType
                + ", route=" + from + "->" + to
                + ", time=" + DateUtil.formatTime(departureTime) + "-" + DateUtil.formatTime(arrivalTime)
                + ", seats=" + availableSeats + "/" + totalSeats
                + ", fare=" + RailwayConstants.CURRENCY_SYMBOL + String.format("%.2f", fare)
                + '}';
    }
}
