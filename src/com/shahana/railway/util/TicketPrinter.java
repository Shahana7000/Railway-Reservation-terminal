package com.shahana.railway.util;

import com.shahana.railway.model.Coach;
import com.shahana.railway.model.Passenger;
import com.shahana.railway.model.Payment;
import com.shahana.railway.model.Seat;
import com.shahana.railway.model.Station;
import com.shahana.railway.model.Ticket;
import com.shahana.railway.model.Train;

public final class TicketPrinter {

    private static final String LINE = "====================================================";
    private static final String THIN_LINE = "----------------------------------------------------";

    private TicketPrinter() {
        // Prevent instantiation
    }

    public static void printTicket(Ticket ticket) {
        System.out.println(formatTicket(ticket, null));
    }

    public static void printTicket(Ticket ticket, Payment payment) {
        System.out.println(formatTicket(ticket, payment));
    }

    public static String formatTicket(Ticket ticket) {
        return formatTicket(ticket, null);
    }

    public static String formatTicket(Ticket ticket, Payment payment) {
        if (ticket == null) {
            return "No ticket details available.";
        }

        Passenger passenger = ticket.getPassenger();
        Train train = ticket.getTrain();
        Coach coach = ticket.getCoach();
        Seat seat = ticket.getSeat();

        StringBuilder sb = new StringBuilder();
        sb.append(LINE).append('\n');
        sb.append("              RAILWAY E-TICKET\n");
        sb.append(LINE).append('\n');
        sb.append(row("Ticket ID", safe(ticket.getTicketId())));
        sb.append(row("Status", ticket.getBookingStatus() != null ? ticket.getBookingStatus().toString() : "N/A"));
        sb.append(row("Booked On", DateUtil.formatDateTime(ticket.getBookingTime())));
        sb.append(THIN_LINE).append('\n');

        sb.append(row("Passenger", passenger != null ? safe(passenger.getName()) : "N/A"));
        sb.append(row("Passenger ID", passenger != null ? safe(passenger.getPassengerId()) : "N/A"));
        if (passenger != null) {
            sb.append(row("Age / Gender", passenger.getAge() + " / " + passenger.getGender()));
        }
        sb.append(THIN_LINE).append('\n');

        if (train != null) {
            sb.append(row("Train", safe(train.getTrainNumber()) + " - " + safe(train.getTrainName())));
            sb.append(row("Type", train.getTrainType() != null ? train.getTrainType().toString() : "N/A"));
            sb.append(row("From", formatStation(train.getSource())));
            sb.append(row("To", formatStation(train.getDestination())));
            sb.append(row("Departure", DateUtil.formatTime(train.getDepartureTime())));
            sb.append(row("Arrival", DateUtil.formatTime(train.getArrivalTime())));
        } else {
            sb.append(row("Train", "N/A"));
        }

        sb.append(row("Journey Date", DateUtil.formatDate(ticket.getJourneyDate())));
        sb.append(row("Coach", coach != null
                ? safe(coach.getCoachName()) + " (" + coach.getCoachType() + ")"
                : "Not Assigned"));
        sb.append(row("Seat", seat != null
                ? seat.getSeatNumber() + " (" + seat.getSeatType() + ")"
                : "Not Assigned"));
        sb.append(THIN_LINE).append('\n');

        sb.append(row("Fare", formatAmount(ticket.getFare())));
        if (payment != null) {
            sb.append(row("Payment ID", safe(payment.getPaymentId())));
            sb.append(row("Payment Mode", payment.getPaymentMode() != null ? payment.getPaymentMode().toString() : "N/A"));
            sb.append(row("Payment Status", payment.getPaymentStatus() != null ? payment.getPaymentStatus().toString() : "N/A"));
        }
        sb.append(LINE);
        return sb.toString();
    }

    public static void printTicketSummaryHeader() {
        System.out.println(String.format(
                "%-12s %-10s %-12s %-12s %-10s %-14s",
                "Ticket ID", "Train", "Journey", "Seat", "Fare", "Status"));
        System.out.println("--------------------------------------------------------------------------");
    }

    public static void printTicketSummaryRow(Ticket ticket) {
        if (ticket == null) {
            return;
        }
        String trainNumber = ticket.getTrain() != null ? safe(ticket.getTrain().getTrainNumber()) : "N/A";
        String seatLabel = ticket.getSeat() != null ? ticket.getSeat().getSeatLabel() : "Waitlist";
        String status = ticket.getBookingStatus() != null ? ticket.getBookingStatus().toString() : "N/A";
        System.out.println(String.format(
                "%-12s %-10s %-12s %-12s %-10s %-14s",
                safe(ticket.getTicketId()),
                trainNumber,
                DateUtil.formatDate(ticket.getJourneyDate()),
                seatLabel,
                formatAmount(ticket.getFare()),
                status));
    }

    private static String row(String label, String value) {
        return String.format("%-16s: %s%n", label, value);
    }

    private static String formatStation(Station station) {
        return station != null ? station.toString() : "N/A";
    }

    private static String formatAmount(double amount) {
        return RailwayConstants.CURRENCY_SYMBOL + String.format("%.2f", amount);
    }

    private static String safe(String value) {
        return value != null && !value.trim().isEmpty() ? value : "N/A";
    }
}
