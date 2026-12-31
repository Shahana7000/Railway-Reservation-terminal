package com.shahana.railway.menu;

import com.shahana.railway.service.ReportService;
import com.shahana.railway.util.InputUtil;
import com.shahana.railway.util.RailwayConstants;

public class ReportMenu {

    private final ReportService reportService;

    public ReportMenu(ReportService reportService) {
        this.reportService = reportService;
    }

    public void show() {
        while (true) {
            System.out.println("\n================ REPORTS MENU ================");
            System.out.println("  1. Full System Summary Report");
            System.out.println("  2. Train & Passenger Totals");
            System.out.println("  3. Booking & Seat Statistics");
            System.out.println("  4. Revenue Breakdown");
            System.out.println("  0. Back");
            System.out.println("==============================================");

            int choice = InputUtil.readIntInRange("Enter choice: ", 0, 4);
            switch (choice) {
                case 1:
                    System.out.println("\n" + reportService.generateSummaryReport());
                    break;
                case 2:
                    showTrainAndPassengerTotals();
                    break;
                case 3:
                    showBookingAndSeatStats();
                    break;
                case 4:
                    showRevenueBreakdown();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
            InputUtil.pressEnterToContinue();
        }
    }

    private void showTrainAndPassengerTotals() {
        System.out.println("\n--- Train & Passenger Totals ---");
        System.out.println("Total Trains     : " + reportService.getTotalTrains());
        System.out.println("Total Passengers : " + reportService.getTotalPassengers());
    }

    private void showBookingAndSeatStats() {
        System.out.println("\n--- Booking & Seat Statistics ---");
        System.out.println("Total Bookings     : " + reportService.getTotalBookings());
        System.out.println("Confirmed Bookings : " + reportService.getConfirmedBookingsCount());
        System.out.println("Today's Bookings   : " + reportService.getTodaysBookingsCount());
        System.out.println("Cancelled Tickets  : " + reportService.getCancelledBookingsCount());
        System.out.println("RAC Count          : " + reportService.getRacCount());
        System.out.println("Waiting List Count : " + reportService.getWaitingListCount());
        System.out.println("Available Seats    : " + reportService.getAvailableSeatsCount());
        System.out.println("Booked Seats       : " + reportService.getBookedSeatsCount());
    }

    private void showRevenueBreakdown() {
        System.out.println("\n--- Revenue Breakdown ---");
        System.out.println("Active Ticket Sales : " + formatMoney(reportService.getGrossRevenue()));
        System.out.println("Total Refunded      : " + formatMoney(reportService.getRefundedAmount()));
        System.out.println("Net Revenue         : " + formatMoney(reportService.getTotalRevenue()));
    }

    private String formatMoney(double amount) {
        return RailwayConstants.CURRENCY_SYMBOL + String.format("%.2f", amount);
    }
}
