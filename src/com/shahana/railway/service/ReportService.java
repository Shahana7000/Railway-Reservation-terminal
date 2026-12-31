package com.shahana.railway.service;

import com.shahana.railway.enums.BookingStatus;
import com.shahana.railway.enums.PaymentStatus;
import com.shahana.railway.enums.SeatStatus;
import com.shahana.railway.model.Payment;
import com.shahana.railway.repository.PassengerRepository;
import com.shahana.railway.repository.PaymentRepository;
import com.shahana.railway.repository.SeatRepository;
import com.shahana.railway.repository.TicketRepository;
import com.shahana.railway.repository.TrainRepository;
import com.shahana.railway.util.FareCalculator;
import com.shahana.railway.util.RailwayConstants;

public class ReportService {

    private final TrainRepository trainRepository;
    private final PassengerRepository passengerRepository;
    private final TicketRepository ticketRepository;
    private final SeatRepository seatRepository;
    private final PaymentRepository paymentRepository;
    private final WaitingListService waitingListService;

    public ReportService(
            TrainRepository trainRepository,
            PassengerRepository passengerRepository,
            TicketRepository ticketRepository,
            SeatRepository seatRepository,
            PaymentRepository paymentRepository,
            WaitingListService waitingListService) {
        this.trainRepository = trainRepository;
        this.passengerRepository = passengerRepository;
        this.ticketRepository = ticketRepository;
        this.seatRepository = seatRepository;
        this.paymentRepository = paymentRepository;
        this.waitingListService = waitingListService;
    }

    public int getTotalTrains() {
        return trainRepository.count();
    }

    public int getTotalPassengers() {
        return passengerRepository.count();
    }

    public int getTotalBookings() {
        return ticketRepository.count();
    }

    public int getConfirmedBookingsCount() {
        return ticketRepository.countByStatus(BookingStatus.CONFIRMED);
    }

    public int getCancelledBookingsCount() {
        return ticketRepository.countByStatus(BookingStatus.CANCELLED);
    }

    public int getTodaysBookingsCount() {
        return ticketRepository.findBookedToday().size();
    }

    public int getAvailableSeatsCount() {
        return seatRepository.countByStatus(SeatStatus.AVAILABLE);
    }

    public int getBookedSeatsCount() {
        return seatRepository.countByStatus(SeatStatus.BOOKED);
    }

    public int getRacCount() {
        return waitingListService.getRacCount();
    }

    public int getWaitingListCount() {
        return waitingListService.getWaitingListCount();
    }

    public double getGrossRevenue() {
        double total = 0.0;
        for (Payment payment : paymentRepository.findByStatus(PaymentStatus.SUCCESS)) {
            total += payment.getAmount();
        }
        return roundToTwoDecimals(total);
    }

    public double getRefundedAmount() {
        double total = 0.0;
        for (Payment payment : paymentRepository.findByStatus(PaymentStatus.REFUNDED)) {
            total += FareCalculator.calculateRefundAmount(payment.getAmount());
        }
        return roundToTwoDecimals(total);
    }

    public double getTotalRevenue() {
        double total = 0.0;
        for (Payment payment : paymentRepository.findAll()) {
            if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) {
                total += payment.getAmount();
            } else if (payment.getPaymentStatus() == PaymentStatus.REFUNDED) {
                total += FareCalculator.calculateCancellationFee(payment.getAmount());
            }
        }
        return roundToTwoDecimals(total);
    }

    public String generateSummaryReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("             SYSTEM SUMMARY REPORT\n");
        sb.append("====================================================\n");
        sb.append(line("Total Trains", String.valueOf(getTotalTrains())));
        sb.append(line("Total Passengers", String.valueOf(getTotalPassengers())));
        sb.append("----------------------------------------------------\n");
        sb.append(line("Total Bookings", String.valueOf(getTotalBookings())));
        sb.append(line("Confirmed Bookings", String.valueOf(getConfirmedBookingsCount())));
        sb.append(line("Today's Bookings", String.valueOf(getTodaysBookingsCount())));
        sb.append(line("Cancelled Tickets", String.valueOf(getCancelledBookingsCount())));
        sb.append(line("RAC Count", String.valueOf(getRacCount())));
        sb.append(line("Waiting List Count", String.valueOf(getWaitingListCount())));
        sb.append("----------------------------------------------------\n");
        sb.append(line("Available Seats", String.valueOf(getAvailableSeatsCount())));
        sb.append(line("Booked Seats", String.valueOf(getBookedSeatsCount())));
        sb.append("----------------------------------------------------\n");
        sb.append(line("Active Ticket Sales", formatMoney(getGrossRevenue())));
        sb.append(line("Total Refunded", formatMoney(getRefundedAmount())));
        sb.append(line("Net Revenue", formatMoney(getTotalRevenue())));
        sb.append("====================================================");
        return sb.toString();
    }

    private String line(String label, String value) {
        return String.format("%-24s: %s%n", label, value);
    }

    private String formatMoney(double amount) {
        return RailwayConstants.CURRENCY_SYMBOL + String.format("%.2f", amount);
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
