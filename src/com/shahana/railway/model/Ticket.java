package com.shahana.railway.model;

import com.shahana.railway.enums.BookingStatus;
import com.shahana.railway.util.DateUtil;
import com.shahana.railway.util.RailwayConstants;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class Ticket {

    private String ticketId;
    private Passenger passenger;
    private Train train;
    private LocalDate journeyDate;
    private LocalDateTime bookingTime;
    private Coach coach;
    private Seat seat;
    private double fare;
    private BookingStatus bookingStatus;

    public Ticket() {
        this.bookingStatus = BookingStatus.PENDING;
    }

    public Ticket(
            String ticketId,
            Passenger passenger,
            Train train,
            LocalDate journeyDate,
            LocalDateTime bookingTime,
            Coach coach,
            Seat seat,
            double fare,
            BookingStatus bookingStatus) {
        this.ticketId = ticketId;
        this.passenger = passenger;
        this.train = train;
        this.journeyDate = journeyDate;
        this.bookingTime = bookingTime;
        this.coach = coach;
        this.seat = seat;
        this.fare = fare;
        this.bookingStatus = bookingStatus != null ? bookingStatus : BookingStatus.PENDING;
    }

    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public void setPassenger(Passenger passenger) {
        this.passenger = passenger;
    }

    public Train getTrain() {
        return train;
    }

    public void setTrain(Train train) {
        this.train = train;
    }

    public LocalDate getJourneyDate() {
        return journeyDate;
    }

    public void setJourneyDate(LocalDate journeyDate) {
        this.journeyDate = journeyDate;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }

    public void setBookingTime(LocalDateTime bookingTime) {
        this.bookingTime = bookingTime;
    }

    public Coach getCoach() {
        return coach;
    }

    public void setCoach(Coach coach) {
        this.coach = coach;
    }

    public Seat getSeat() {
        return seat;
    }

    public void setSeat(Seat seat) {
        this.seat = seat;
    }

    public double getFare() {
        return fare;
    }

    public void setFare(double fare) {
        this.fare = fare;
    }

    public BookingStatus getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(BookingStatus bookingStatus) {
        this.bookingStatus = bookingStatus != null ? bookingStatus : BookingStatus.PENDING;
    }

    public int getSeatNumber() {
        return seat != null ? seat.getSeatNumber() : 0;
    }

    public String getCoachName() {
        return coach != null ? coach.getCoachName() : "N/A";
    }

    public boolean isConfirmed() {
        return bookingStatus == BookingStatus.CONFIRMED;
    }

    public boolean isRac() {
        return bookingStatus == BookingStatus.RAC;
    }

    public boolean isWaitingList() {
        return bookingStatus == BookingStatus.WAITING_LIST;
    }

    public boolean isCancelled() {
        return bookingStatus == BookingStatus.CANCELLED;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Ticket)) {
            return false;
        }
        Ticket other = (Ticket) obj;
        return Objects.equals(ticketId, other.ticketId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ticketId);
    }

    @Override
    public String toString() {
        String passengerName = passenger != null ? passenger.getName() : "N/A";
        String trainNumber = train != null ? train.getTrainNumber() : "N/A";
        String seatInfo = seat != null ? seat.getSeatLabel() : "Unassigned";
        return "Ticket{"
                + "ticketId='" + ticketId + '\''
                + ", passenger='" + passengerName + '\''
                + ", train='" + trainNumber + '\''
                + ", journeyDate=" + DateUtil.formatDate(journeyDate)
                + ", seat='" + seatInfo + '\''
                + ", fare=" + RailwayConstants.CURRENCY_SYMBOL + String.format("%.2f", fare)
                + ", status=" + bookingStatus
                + '}';
    }
}
