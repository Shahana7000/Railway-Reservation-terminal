package com.shahana.railway.menu;

import com.shahana.railway.enums.CoachType;
import com.shahana.railway.enums.PaymentMode;
import com.shahana.railway.enums.SeatType;
import com.shahana.railway.exception.InvalidBookingException;
import com.shahana.railway.exception.PassengerNotFoundException;
import com.shahana.railway.exception.SeatNotAvailableException;
import com.shahana.railway.exception.TicketNotFoundException;
import com.shahana.railway.exception.TrainNotFoundException;
import com.shahana.railway.model.Coach;
import com.shahana.railway.model.Passenger;
import com.shahana.railway.model.Payment;
import com.shahana.railway.model.Ticket;
import com.shahana.railway.model.Train;
import com.shahana.railway.service.BookingService;
import com.shahana.railway.service.PaymentService;
import com.shahana.railway.service.SeatService;
import com.shahana.railway.service.TicketService;
import com.shahana.railway.service.TrainService;
import com.shahana.railway.service.WaitingListService;
import com.shahana.railway.util.DateUtil;
import com.shahana.railway.util.FareCalculator;
import com.shahana.railway.util.InputUtil;
import com.shahana.railway.util.RailwayConstants;
import com.shahana.railway.util.TicketPrinter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class BookingMenu {

    private final BookingService bookingService;
    private final TrainService trainService;
    private final SeatService seatService;
    private final PaymentService paymentService;
    private final TicketService ticketService;
    private final WaitingListService waitingListService;

    public BookingMenu(
            BookingService bookingService,
            TrainService trainService,
            SeatService seatService,
            PaymentService paymentService,
            TicketService ticketService,
            WaitingListService waitingListService) {
        this.bookingService = bookingService;
        this.trainService = trainService;
        this.seatService = seatService;
        this.paymentService = paymentService;
        this.ticketService = ticketService;
        this.waitingListService = waitingListService;
    }

    public void show(Passenger passenger) {
        while (true) {
            System.out.println("\n================ BOOKING MENU ================");
            System.out.println("  1. Book Ticket");
            System.out.println("  2. Cancel Ticket");
            System.out.println("  3. View Ticket Details");
            System.out.println("  4. Check Seat Availability");
            System.out.println("  0. Back");
            System.out.println("==============================================");

            int choice = InputUtil.readIntInRange("Enter choice: ", 0, 4);
            switch (choice) {
                case 1:
                    bookTicketFlow(passenger);
                    break;
                case 2:
                    cancelTicketFlow(passenger);
                    break;
                case 3:
                    viewTicketFlow(passenger);
                    break;
                case 4:
                    checkAvailabilityFlow();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
            InputUtil.pressEnterToContinue();
        }
    }

    private void bookTicketFlow(Passenger passenger) {
        List<Train> trains = trainService.getAllTrains();
        if (trains.isEmpty()) {
            System.out.println("No trains are currently available.");
            return;
        }

        System.out.println("\n--- Available Trains ---");
        for (Train train : trains) {
            System.out.println("  " + train);
        }

        String trainNumber = InputUtil.readNonEmptyString("\nEnter Train Number: ");
        try {
            Train train = trainService.getTrainByNumber(trainNumber);
            List<Coach> coaches = trainService.getCoachesForTrain(trainNumber);
            if (coaches.isEmpty()) {
                System.out.println("This train has no coaches configured yet.");
                return;
            }

            LocalDate journeyDate = InputUtil.readDate("Enter Journey Date");
            if (!DateUtil.isWithinBookingWindow(journeyDate)) {
                System.out.println("Journey date must be between today and "
                        + RailwayConstants.MAX_ADVANCE_BOOKING_DAYS + " days ahead.");
                return;
            }

            CoachType coachType = chooseCoachType(train, coaches);
            int availableInClass = seatService.countAvailableSeatsByTrainAndCoachType(trainNumber, coachType);
            boolean allowWaitlist = false;
            SeatType preferredSeatType = null;

            if (availableInClass == 0) {
                System.out.println("No confirmed seats left in " + coachType + ".");
                allowWaitlist = InputUtil.readBoolean("Would you like to join RAC / Waiting List if slots exist?");
                if (!allowWaitlist) {
                    System.out.println("Booking cancelled.");
                    return;
                }
            } else {
                boolean hasPreference = InputUtil.readBoolean("Do you have a seat preference?");
                if (hasPreference) {
                    preferredSeatType = InputUtil.readEnum("Select Seat Preference:", SeatType.class);
                }
            }

            double estimatedFare = bookingService.estimateFare(trainNumber, coachType);
            System.out.println("Estimated Fare: " + RailwayConstants.CURRENCY_SYMBOL
                    + String.format("%.2f", estimatedFare));
            PaymentMode paymentMode = InputUtil.readEnum("Select Payment Mode:", PaymentMode.class);

            if (!InputUtil.readBoolean("Confirm booking and proceed with payment?")) {
                System.out.println("Booking cancelled.");
                return;
            }

            Ticket ticket = bookingService.bookTicket(
                    passenger.getPassengerId(),
                    trainNumber,
                    journeyDate,
                    coachType,
                    preferredSeatType,
                    paymentMode,
                    allowWaitlist);

            Payment payment = paymentService.getPaymentByTicketId(ticket.getTicketId()).orElse(null);
            System.out.println("\nBooking completed successfully!");
            TicketPrinter.printTicket(ticket, payment);
            printQueuePositionIfApplicable(ticket);

        } catch (TrainNotFoundException
                 | PassengerNotFoundException
                 | SeatNotAvailableException
                 | InvalidBookingException ex) {
            System.out.println("Booking failed: " + ex.getMessage());
        }
    }

    private void cancelTicketFlow(Passenger passenger) {
        List<Ticket> currentBookings = ticketService.getCurrentBookingsForPassenger(passenger.getPassengerId());
        if (currentBookings.isEmpty()) {
            System.out.println("You have no active bookings to cancel.");
            return;
        }

        System.out.println("\n--- Your Active Bookings ---");
        TicketPrinter.printTicketSummaryHeader();
        for (Ticket ticket : currentBookings) {
            TicketPrinter.printTicketSummaryRow(ticket);
        }

        String ticketId = InputUtil.readNonEmptyString("\nEnter Ticket ID to cancel: ");
        try {
            Ticket ticket = ticketService.getTicketById(ticketId);
            if (ticket.getPassenger() == null
                    || !passenger.getPassengerId().equals(ticket.getPassenger().getPassengerId())) {
                System.out.println("You can only cancel your own tickets.");
                return;
            }
            double fee = FareCalculator.calculateCancellationFee(ticket.getFare());
            double expectedRefund = FareCalculator.calculateRefundAmount(ticket.getFare());
            System.out.println("Cancellation Fee : " + formatMoney(fee));
            System.out.println("Expected Refund  : " + formatMoney(expectedRefund));

            if (!InputUtil.readBoolean("Confirm ticket cancellation?")) {
                System.out.println("Cancellation aborted.");
                return;
            }

            double refundAmount = bookingService.cancelTicket(ticketId, passenger.getPassengerId());
            System.out.println("Ticket " + ticketId + " cancelled. Refund amount: " + formatMoney(refundAmount));
        } catch (TicketNotFoundException | InvalidBookingException ex) {
            System.out.println("Cancellation failed: " + ex.getMessage());
        }
    }

    private void viewTicketFlow(Passenger passenger) {
        String ticketId = InputUtil.readNonEmptyString("Enter Ticket ID: ");
        try {
            Ticket ticket = ticketService.getTicketById(ticketId);
            if (ticket.getPassenger() == null
                    || !passenger.getPassengerId().equals(ticket.getPassenger().getPassengerId())) {
                System.out.println("You can only view your own tickets.");
                return;
            }
            Payment payment = paymentService.getPaymentByTicketId(ticket.getTicketId()).orElse(null);
            TicketPrinter.printTicket(ticket, payment);
            printQueuePositionIfApplicable(ticket);
        } catch (TicketNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void checkAvailabilityFlow() {
        String trainNumber = InputUtil.readNonEmptyString("Enter Train Number: ");
        try {
            Train train = trainService.getTrainByNumber(trainNumber);
            List<Coach> coaches = trainService.getCoachesForTrain(trainNumber);
            System.out.println("\nTrain: " + train.getTrainNumber() + " - " + train.getTrainName());
            if (coaches.isEmpty()) {
                System.out.println("No coaches configured for this train.");
                return;
            }
            for (Coach coach : coaches) {
                double fare = FareCalculator.calculateFare(train, coach.getCoachType());
                System.out.printf("  %-5s | %-12s | Available: %2d/%-2d | Fare: %s%n",
                        coach.getCoachName(),
                        coach.getCoachType(),
                        coach.getAvailableSeats(),
                        coach.getTotalSeats(),
                        formatMoney(fare));
            }
        } catch (TrainNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private CoachType chooseCoachType(Train train, List<Coach> coaches) {
        Set<CoachType> uniqueTypes = new LinkedHashSet<>();
        for (Coach coach : coaches) {
            if (coach.getCoachType() != null) {
                uniqueTypes.add(coach.getCoachType());
            }
        }
        List<CoachType> coachTypes = new ArrayList<>(uniqueTypes);
        System.out.println("\nAvailable Classes:");
        for (int i = 0; i < coachTypes.size(); i++) {
            CoachType type = coachTypes.get(i);
            int available = seatService.countAvailableSeatsByTrainAndCoachType(train.getTrainNumber(), type);
            double fare = FareCalculator.calculateFare(train, type);
            System.out.printf("  %d. %-12s | Available: %2d | Fare: %s%n",
                    i + 1, type, available, formatMoney(fare));
        }
        int choice = InputUtil.readIntInRange("Select class: ", 1, coachTypes.size());
        return coachTypes.get(choice - 1);
    }

    private void printQueuePositionIfApplicable(Ticket ticket) {
        if (ticket.isRac()) {
            int pos = waitingListService.getRacPosition(ticket.getTicketId());
            if (pos > 0) {
                System.out.println("RAC Queue Position: " + pos);
            }
        } else if (ticket.isWaitingList()) {
            int pos = waitingListService.getWaitingListPosition(ticket.getTicketId());
            if (pos > 0) {
                System.out.println("Waiting List Position: WL-" + pos);
            }
        }
    }

    private String formatMoney(double amount) {
        return RailwayConstants.CURRENCY_SYMBOL + String.format("%.2f", amount);
    }
}
