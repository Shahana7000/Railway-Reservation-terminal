package com.shahana.railway.model;

import com.shahana.railway.enums.SeatStatus;
import com.shahana.railway.enums.SeatType;

import java.util.Objects;

public class Seat {

    private String seatId;
    private int seatNumber;
    private Coach coach;
    private SeatType seatType;
    private SeatStatus seatStatus;

    public Seat() {
        this.seatStatus = SeatStatus.AVAILABLE;
    }

    public Seat(String seatId, int seatNumber, Coach coach, SeatType seatType) {
        this(seatId, seatNumber, coach, seatType, SeatStatus.AVAILABLE);
    }

    public Seat(String seatId, int seatNumber, Coach coach, SeatType seatType, SeatStatus seatStatus) {
        this.seatId = seatId;
        this.seatNumber = seatNumber;
        this.coach = coach;
        this.seatType = seatType;
        this.seatStatus = seatStatus != null ? seatStatus : SeatStatus.AVAILABLE;
    }

    public String getSeatId() {
        return seatId;
    }

    public void setSeatId(String seatId) {
        this.seatId = seatId;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
    }

    public Coach getCoach() {
        return coach;
    }

    public void setCoach(Coach coach) {
        this.coach = coach;
    }

    public SeatType getSeatType() {
        return seatType;
    }

    public void setSeatType(SeatType seatType) {
        this.seatType = seatType;
    }

    public SeatStatus getSeatStatus() {
        return seatStatus;
    }

    public void setSeatStatus(SeatStatus seatStatus) {
        this.seatStatus = seatStatus != null ? seatStatus : SeatStatus.AVAILABLE;
    }

    public boolean isAvailable() {
        return seatStatus == SeatStatus.AVAILABLE;
    }

    public String getSeatLabel() {
        String coachName = coach != null && coach.getCoachName() != null ? coach.getCoachName() : "N/A";
        return coachName + "-" + seatNumber;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Seat)) {
            return false;
        }
        Seat other = (Seat) obj;
        return Objects.equals(seatId, other.seatId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(seatId);
    }

    @Override
    public String toString() {
        String coachName = coach != null ? coach.getCoachName() : "N/A";
        return "Seat{"
                + "seatId='" + seatId + '\''
                + ", seatNumber=" + seatNumber
                + ", coach='" + coachName + '\''
                + ", seatType=" + seatType
                + ", seatStatus=" + seatStatus
                + '}';
    }
}
