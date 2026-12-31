package com.shahana.railway.model;

import com.shahana.railway.enums.CoachType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Coach {

    private String coachId;
    private String coachName;
    private CoachType coachType;
    private String trainNumber;
    private int totalSeats;
    private int availableSeats;
    private List<Seat> seats;

    public Coach() {
        this.seats = new ArrayList<>();
    }

    public Coach(String coachId, String coachName, CoachType coachType, String trainNumber, int totalSeats) {
        this.coachId = coachId;
        this.coachName = coachName;
        this.coachType = coachType;
        this.trainNumber = trainNumber;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
        this.seats = new ArrayList<>();
    }

    public String getCoachId() {
        return coachId;
    }

    public void setCoachId(String coachId) {
        this.coachId = coachId;
    }

    public String getCoachName() {
        return coachName;
    }

    public void setCoachName(String coachName) {
        this.coachName = coachName;
    }

    public CoachType getCoachType() {
        return coachType;
    }

    public void setCoachType(CoachType coachType) {
        this.coachType = coachType;
    }

    public String getTrainNumber() {
        return trainNumber;
    }

    public void setTrainNumber(String trainNumber) {
        this.trainNumber = trainNumber;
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

    public List<Seat> getSeats() {
        return Collections.unmodifiableList(seats);
    }

    public void setSeats(List<Seat> seats) {
        this.seats = seats == null ? new ArrayList<>() : new ArrayList<>(seats);
    }

    public void addSeat(Seat seat) {
        if (seat != null && !seats.contains(seat)) {
            seats.add(seat);
            seat.setCoach(this);
        }
    }

    public void incrementAvailableSeats() {
        if (availableSeats < totalSeats) {
            availableSeats++;
        }
    }

    public void decrementAvailableSeats() {
        if (availableSeats > 0) {
            availableSeats--;
        }
    }

    public void recalculateAvailableSeats() {
        int count = 0;
        for (Seat seat : seats) {
            if (seat.isAvailable()) {
                count++;
            }
        }
        this.availableSeats = count;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Coach)) {
            return false;
        }
        Coach other = (Coach) obj;
        return Objects.equals(coachId, other.coachId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(coachId);
    }

    @Override
    public String toString() {
        return "Coach{"
                + "coachId='" + coachId + '\''
                + ", coachName='" + coachName + '\''
                + ", coachType=" + coachType
                + ", trainNumber='" + trainNumber + '\''
                + ", availableSeats=" + availableSeats
                + "/" + totalSeats
                + '}';
    }
}
