package com.shahana.railway.menu;

import com.shahana.railway.enums.CoachType;
import com.shahana.railway.enums.TrainType;
import com.shahana.railway.exception.DuplicateTrainException;
import com.shahana.railway.exception.InvalidBookingException;
import com.shahana.railway.exception.TicketNotFoundException;
import com.shahana.railway.exception.TrainNotFoundException;
import com.shahana.railway.model.Coach;
import com.shahana.railway.model.Passenger;
import com.shahana.railway.model.Route;
import com.shahana.railway.model.Station;
import com.shahana.railway.model.Ticket;
import com.shahana.railway.model.Train;
import com.shahana.railway.service.AuthenticationService;
import com.shahana.railway.service.BookingService;
import com.shahana.railway.service.PassengerService;
import com.shahana.railway.service.TicketService;
import com.shahana.railway.service.TrainService;
import com.shahana.railway.service.WaitingListService;
import com.shahana.railway.util.DateUtil;
import com.shahana.railway.util.IdGenerator;
import com.shahana.railway.util.InputUtil;
import com.shahana.railway.util.RailwayConstants;
import com.shahana.railway.util.TicketPrinter;

import java.time.LocalTime;
import java.util.List;

public class AdminMenu {

    private final AuthenticationService authenticationService;
    private final TrainService trainService;
    private final PassengerService passengerService;
    private final TicketService ticketService;
    private final WaitingListService waitingListService;
    private final BookingService bookingService;
    private final ReportMenu reportMenu;

    public AdminMenu(
            AuthenticationService authenticationService,
            TrainService trainService,
            PassengerService passengerService,
            TicketService ticketService,
            WaitingListService waitingListService,
            BookingService bookingService,
            ReportMenu reportMenu) {
        this.authenticationService = authenticationService;
        this.trainService = trainService;
        this.passengerService = passengerService;
        this.ticketService = ticketService;
        this.waitingListService = waitingListService;
        this.bookingService = bookingService;
        this.reportMenu = reportMenu;
    }

    public void show() {
        while (true) {
            if (authenticationService.getCurrentAdmin() == null) {
                System.out.println("Session expired. Returning to main menu.");
                return;
            }

            System.out.println("\n================= ADMIN MENU =================");
            System.out.println("Admin: " + authenticationService.getCurrentAdmin().getName());
            System.out.println("  1. Add Train");
            System.out.println("  2. Add Coach to Train");
            System.out.println("  3. Update Train");
            System.out.println("  4. Delete Train");
            System.out.println("  5. View All Trains");
            System.out.println("  6. Search Train by Number");
            System.out.println("  7. View All Bookings");
            System.out.println("  8. View Today's Bookings");
            System.out.println("  9. View Cancelled Tickets");
            System.out.println(" 10. View RAC & Waiting List");
            System.out.println(" 11. View All Passengers");
            System.out.println(" 12. Cancel Ticket (Admin)");
            System.out.println(" 13. Reports");
            System.out.println("  0. Logout");
            System.out.println("==============================================");

            int choice = InputUtil.readIntInRange("Enter choice: ", 0, 13);
            switch (choice) {
                case 1:
                    addTrainFlow();
                    break;
                case 2:
                    addCoachFlow();
                    break;
                case 3:
                    updateTrainFlow();
                    break;
                case 4:
                    deleteTrainFlow();
                    break;
                case 5:
                    viewAllTrains();
                    break;
                case 6:
                    searchTrainByNumber();
                    break;
                case 7:
                    printTicketList("All Bookings", ticketService.getAllTickets());
                    break;
                case 8:
                    printTicketList("Today's Bookings", ticketService.getTodaysBookings());
                    break;
                case 9:
                    printTicketList("Cancelled Tickets", ticketService.getCancelledTickets());
                    break;
                case 10:
                    viewRacAndWaitingList();
                    break;
                case 11:
                    viewAllPassengers();
                    break;
                case 12:
                    cancelTicketAdmin();
                    break;
                case 13:
                    reportMenu.show();
                    continue;
                case 0:
                    authenticationService.logout();
                    System.out.println("Logged out successfully.");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
            InputUtil.pressEnterToContinue();
        }
    }

    private void addTrainFlow() {
        System.out.println("\n--- Add New Train ---");
        String trainNumber = InputUtil.readNonEmptyString("Train Number (5 digits): ");
        String trainName = InputUtil.readNonEmptyString("Train Name: ");
        TrainType trainType = InputUtil.readEnum("Select Train Type:", TrainType.class);

        Station source = promptForStation("Select Source Station:");
        Station destination = promptForStation("Select Destination Station:");
        double distanceKm = InputUtil.readDoublePositive("Distance (km): ");
        LocalTime departure = InputUtil.readTime("Departure Time");
        LocalTime arrival = InputUtil.readTime("Arrival Time");
        double baseFare = InputUtil.readDoublePositive("Base Fare (" + RailwayConstants.CURRENCY_SYMBOL + "): ");

        Route route = new Route("RT-" + trainNumber.trim(), source, destination, distanceKm);
        Train train = new Train(
                IdGenerator.nextTrainId(),
                trainNumber.trim(),
                trainName.trim(),
                trainType,
                route,
                departure,
                arrival,
                0,
                baseFare);

        try {
            trainService.addTrain(train);
            System.out.println("Train added successfully: " + train);
            while (InputUtil.readBoolean("Add a coach to this train now?")) {
                addCoachToSpecificTrain(train.getTrainNumber());
            }
        } catch (DuplicateTrainException | IllegalArgumentException ex) {
            System.out.println("Failed to add train: " + ex.getMessage());
        }
    }

    private void addCoachFlow() {
        String trainNumber = InputUtil.readNonEmptyString("Enter Train Number: ");
        addCoachToSpecificTrain(trainNumber);
    }

    private void addCoachToSpecificTrain(String trainNumber) {
        String coachName = InputUtil.readNonEmptyString("Coach Name (e.g., S1, B1, A1): ");
        CoachType coachType = InputUtil.readEnum("Select Coach Type:", CoachType.class);
        int totalSeats = InputUtil.readIntInRange("Total Seats: ", 1, 120);
        try {
            Coach coach = trainService.addCoachToTrain(trainNumber, coachName, coachType, totalSeats);
            System.out.println("Coach added (seats auto-generated): " + coach);
        } catch (TrainNotFoundException | IllegalArgumentException ex) {
            System.out.println("Failed to add coach: " + ex.getMessage());
        }
    }

    private void updateTrainFlow() {
        String trainNumber = InputUtil.readNonEmptyString("Enter Train Number to update: ");
        try {
            Train existing = trainService.getTrainByNumber(trainNumber);
            System.out.println("Current: " + existing);
            System.out.println("(Press Enter to keep existing value)");

            String newName = InputUtil.readString("New Name [" + existing.getTrainName() + "]: ");
            TrainType newType = null;
            if (InputUtil.readBoolean("Change train type?")) {
                newType = InputUtil.readEnum("Select Train Type:", TrainType.class);
            }
            LocalTime newDeparture = readOptionalTime("New Departure (" + RailwayConstants.TIME_PATTERN + "): ");
            LocalTime newArrival = readOptionalTime("New Arrival (" + RailwayConstants.TIME_PATTERN + "): ");

            double newFare = 0;
            String fareInput = InputUtil.readString("New Base Fare [" + existing.getFare() + "]: ");
            if (!fareInput.isEmpty()) {
                try {
                    double parsed = Double.parseDouble(fareInput);
                    if (parsed > 0 && Double.isFinite(parsed)) {
                        newFare = parsed;
                    } else {
                        System.out.println("Invalid fare ignored; keeping previous fare.");
                    }
                } catch (NumberFormatException ex) {
                    System.out.println("Invalid fare ignored; keeping previous fare.");
                }
            }

            Train updated = trainService.updateTrain(
                    trainNumber, newName, newType, newDeparture, newArrival, newFare);
            System.out.println("Train updated: " + updated);
        } catch (TrainNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void deleteTrainFlow() {
        String trainNumber = InputUtil.readNonEmptyString("Enter Train Number to delete: ");
        try {
            Train train = trainService.getTrainByNumber(trainNumber);
            System.out.println("Selected: " + train);
            if (!InputUtil.readBoolean("Delete this train and all its coaches/seats?")) {
                System.out.println("Deletion cancelled.");
                return;
            }
            trainService.deleteTrain(trainNumber);
            System.out.println("Train " + trainNumber + " deleted.");
        } catch (TrainNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void viewAllTrains() {
        List<Train> trains = trainService.getAllTrains();
        if (trains.isEmpty()) {
            System.out.println("No trains found.");
            return;
        }
        System.out.println("\n--- All Trains (" + trains.size() + ") ---");
        for (Train train : trains) {
            System.out.println("  " + train);
        }
    }

    private void searchTrainByNumber() {
        String trainNumber = InputUtil.readNonEmptyString("Enter Train Number: ");
        try {
            Train train = trainService.getTrainByNumber(trainNumber);
            System.out.println("\n" + train);
            List<Coach> coaches = trainService.getCoachesForTrain(trainNumber);
            if (!coaches.isEmpty()) {
                System.out.println("Coaches:");
                for (Coach coach : coaches) {
                    System.out.println("  " + coach);
                }
            }
        } catch (TrainNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void viewRacAndWaitingList() {
        printTicketList("RAC Queue", waitingListService.getRacList());
        printTicketList("Waiting List Queue", waitingListService.getWaitingList());
    }

    private void viewAllPassengers() {
        List<Passenger> passengers = passengerService.getAllPassengers();
        if (passengers.isEmpty()) {
            System.out.println("No passengers registered.");
            return;
        }
        System.out.println("\n--- Registered Passengers (" + passengers.size() + ") ---");
        for (Passenger passenger : passengers) {
            System.out.println("  " + passenger);
        }
    }

    private void cancelTicketAdmin() {
        String ticketId = InputUtil.readNonEmptyString("Enter Ticket ID to cancel: ");
        try {
            double refund = bookingService.cancelTicket(ticketId);
            System.out.println("Ticket " + ticketId + " cancelled. Refund amount: "
                    + RailwayConstants.CURRENCY_SYMBOL + String.format("%.2f", refund));
        } catch (TicketNotFoundException | InvalidBookingException ex) {
            System.out.println("Cancellation failed: " + ex.getMessage());
        }
    }

    private Station promptForStation(String heading) {
        List<Station> stations = trainService.getAllStations();
        if (!stations.isEmpty()) {
            System.out.println("\n" + heading);
            for (int i = 0; i < stations.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + stations.get(i));
            }
            System.out.println("  0. Create a new station");
            int choice = InputUtil.readIntInRange("Select option: ", 0, stations.size());
            if (choice > 0) {
                return stations.get(choice - 1);
            }
        }
        while (true) {
            try {
                String code = InputUtil.readNonEmptyString("Station Code (2-5 letters): ");
                String name = InputUtil.readNonEmptyString("Station Name: ");
                String city = InputUtil.readString("City: ");
                String state = InputUtil.readString("State: ");
                return trainService.addStation(code, name, city, state);
            } catch (IllegalArgumentException ex) {
                System.out.println("Invalid station details: " + ex.getMessage());
            }
        }
    }

    private LocalTime readOptionalTime(String prompt) {
        String input = InputUtil.readString(prompt);
        if (input.isEmpty()) {
            return null;
        }
        if (DateUtil.isValidTime(input)) {
            return DateUtil.parseTime(input);
        }
        System.out.println("Invalid time ignored; keeping previous time.");
        return null;
    }

    private void printTicketList(String title, List<Ticket> tickets) {
        System.out.println("\n--- " + title + " (" + tickets.size() + ") ---");
        if (tickets.isEmpty()) {
            System.out.println("None.");
            return;
        }
        TicketPrinter.printTicketSummaryHeader();
        for (Ticket ticket : tickets) {
            TicketPrinter.printTicketSummaryRow(ticket);
        }
    }
}
