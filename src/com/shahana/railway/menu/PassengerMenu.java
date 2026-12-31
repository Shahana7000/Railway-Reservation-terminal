package com.shahana.railway.menu;

import com.shahana.railway.enums.Gender;
import com.shahana.railway.enums.TrainType;
import com.shahana.railway.exception.AuthenticationException;
import com.shahana.railway.exception.DuplicatePassengerException;
import com.shahana.railway.exception.PassengerNotFoundException;
import com.shahana.railway.exception.TicketNotFoundException;
import com.shahana.railway.exception.TrainNotFoundException;
import com.shahana.railway.model.Coach;
import com.shahana.railway.model.Passenger;
import com.shahana.railway.model.Payment;
import com.shahana.railway.model.Ticket;
import com.shahana.railway.model.Train;
import com.shahana.railway.service.AuthenticationService;
import com.shahana.railway.service.PassengerService;
import com.shahana.railway.service.PaymentService;
import com.shahana.railway.service.TicketService;
import com.shahana.railway.service.TrainService;
import com.shahana.railway.util.FareCalculator;
import com.shahana.railway.util.InputUtil;
import com.shahana.railway.util.RailwayConstants;
import com.shahana.railway.util.TicketPrinter;

import java.util.List;

public class PassengerMenu {

    private final AuthenticationService authenticationService;
    private final PassengerService passengerService;
    private final TrainService trainService;
    private final TicketService ticketService;
    private final PaymentService paymentService;
    private final BookingMenu bookingMenu;

    public PassengerMenu(
            AuthenticationService authenticationService,
            PassengerService passengerService,
            TrainService trainService,
            TicketService ticketService,
            PaymentService paymentService,
            BookingMenu bookingMenu) {
        this.authenticationService = authenticationService;
        this.passengerService = passengerService;
        this.trainService = trainService;
        this.ticketService = ticketService;
        this.paymentService = paymentService;
        this.bookingMenu = bookingMenu;
    }

    public void show() {
        while (true) {
            Passenger current = authenticationService.getCurrentPassenger();
            if (current == null) {
                System.out.println("Session expired. Returning to main menu.");
                return;
            }

            System.out.println("\n=============== PASSENGER MENU ===============");
            System.out.println("Welcome, " + current.getName() + " (" + current.getPassengerId() + ")");
            System.out.println("  1. View Profile");
            System.out.println("  2. Update Profile");
            System.out.println("  3. Change Password");
            System.out.println("  4. Search Trains");
            System.out.println("  5. View Train Details & Seat Availability");
            System.out.println("  6. Book / Manage Tickets");
            System.out.println("  7. View Ticket by ID");
            System.out.println("  8. View Booking History");
            System.out.println("  0. Logout");
            System.out.println("==============================================");

            int choice = InputUtil.readIntInRange("Enter choice: ", 0, 8);
            switch (choice) {
                case 1:
                    viewProfile(current);
                    break;
                case 2:
                    updateProfile(current);
                    break;
                case 3:
                    changePassword(current);
                    break;
                case 4:
                    searchTrainsMenu();
                    break;
                case 5:
                    viewTrainDetails();
                    break;
                case 6:
                    bookingMenu.show(current);
                    continue;
                case 7:
                    viewTicketById(current);
                    break;
                case 8:
                    bookingHistoryMenu(current);
                    break;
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

    private void viewProfile(Passenger passenger) {
        System.out.println("\n--- Your Profile ---");
        System.out.println("Passenger ID : " + passenger.getPassengerId());
        System.out.println("Name         : " + passenger.getName());
        System.out.println("Age          : " + passenger.getAge());
        System.out.println("Gender       : " + passenger.getGender());
        System.out.println("Phone        : " + passenger.getPhone());
        System.out.println("Email        : " + passenger.getEmail());
    }

    private void updateProfile(Passenger current) {
        System.out.println("\n--- Update Profile (press Enter to keep current value) ---");
        String nameInput = InputUtil.readString("Name [" + current.getName() + "]: ");
        String name = nameInput.isEmpty() ? current.getName() : nameInput;

        int age = current.getAge();
        String ageInput = InputUtil.readString("Age [" + current.getAge() + "]: ");
        if (!ageInput.isEmpty()) {
            try {
                age = Integer.parseInt(ageInput);
            } catch (NumberFormatException ex) {
                System.out.println("Invalid age entered. Keeping previous value.");
            }
        }

        Gender gender = current.getGender();
        if (InputUtil.readBoolean("Update gender (currently " + current.getGender() + ")?")) {
            gender = InputUtil.readEnum("Select Gender:", Gender.class);
        }

        String phoneInput = InputUtil.readString("Phone [" + current.getPhone() + "]: ");
        String phone = phoneInput.isEmpty() ? current.getPhone() : phoneInput;

        String emailInput = InputUtil.readString("Email [" + current.getEmail() + "]: ");
        String email = emailInput.isEmpty() ? current.getEmail() : emailInput;

        try {
            Passenger updated = passengerService.updateProfile(
                    current.getPassengerId(), name, age, gender, phone, email);
            authenticationService.refreshCurrentPassenger(updated);
            System.out.println("Profile updated successfully.");
        } catch (PassengerNotFoundException | DuplicatePassengerException | IllegalArgumentException ex) {
            System.out.println("Update failed: " + ex.getMessage());
        }
    }

    private void changePassword(Passenger current) {
        String oldPassword = InputUtil.readPassword("Current Password: ");
        String newPassword = InputUtil.readPassword("New Password: ");
        String confirmPassword = InputUtil.readPassword("Confirm New Password: ");

        if (!newPassword.equals(confirmPassword)) {
            System.out.println("New passwords do not match.");
            return;
        }
        try {
            authenticationService.changePassengerPassword(current.getPassengerId(), oldPassword, newPassword);
            System.out.println("Password updated successfully.");
        } catch (PassengerNotFoundException | AuthenticationException ex) {
            System.out.println("Failed: " + ex.getMessage());
        }
    }

    private void searchTrainsMenu() {
        System.out.println("\n--- Search Trains ---");
        System.out.println("  1. By Source & Destination");
        System.out.println("  2. By Train Number");
        System.out.println("  3. By Source Station/City");
        System.out.println("  4. By Destination Station/City");
        System.out.println("  5. By Train Type");
        System.out.println("  6. View All Trains");
        System.out.println("  0. Back");

        int choice = InputUtil.readIntInRange("Select option: ", 0, 6);
        List<Train> results;
        switch (choice) {
            case 1:
                String source = InputUtil.readNonEmptyString("From (code/name/city): ");
                String destination = InputUtil.readNonEmptyString("To (code/name/city): ");
                results = trainService.searchTrains(source, destination);
                break;
            case 2:
                String number = InputUtil.readNonEmptyString("Train Number: ");
                try {
                    System.out.println("\n" + trainService.getTrainByNumber(number));
                } catch (TrainNotFoundException ex) {
                    System.out.println(ex.getMessage());
                }
                return;
            case 3:
                results = trainService.searchBySource(InputUtil.readNonEmptyString("Source (code/name/city): "));
                break;
            case 4:
                results = trainService.searchByDestination(
                        InputUtil.readNonEmptyString("Destination (code/name/city): "));
                break;
            case 5:
                TrainType type = InputUtil.readEnum("Select Train Type:", TrainType.class);
                results = trainService.searchByType(type);
                break;
            case 6:
                results = trainService.getAllTrains();
                break;
            case 0:
            default:
                return;
        }
        printTrainList(results);
    }

    private void viewTrainDetails() {
        String trainNumber = InputUtil.readNonEmptyString("Enter Train Number: ");
        try {
            Train train = trainService.getTrainByNumber(trainNumber);
            System.out.println("\n" + train);
            if (train.getRoute() != null) {
                System.out.println("Route    : " + train.getRoute().getRouteSummary()
                        + " (" + train.getRoute().getDistanceKm() + " km)");
                if (!train.getRoute().getStops().isEmpty()) {
                    System.out.println("Stops    : " + train.getRoute().getStops());
                }
            }
            List<Coach> coaches = trainService.getCoachesForTrain(trainNumber);
            if (coaches.isEmpty()) {
                System.out.println("Coaches  : None configured.");
                return;
            }
            System.out.println("Coaches:");
            for (Coach coach : coaches) {
                double fare = FareCalculator.calculateFare(train, coach.getCoachType());
                System.out.printf("  %-5s | %-12s | Available: %2d/%-2d | Fare: %s%s%n",
                        coach.getCoachName(),
                        coach.getCoachType(),
                        coach.getAvailableSeats(),
                        coach.getTotalSeats(),
                        RailwayConstants.CURRENCY_SYMBOL,
                        String.format("%.2f", fare));
            }
        } catch (TrainNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void viewTicketById(Passenger current) {
        String ticketId = InputUtil.readNonEmptyString("Enter Ticket ID: ");
        try {
            Ticket ticket = ticketService.getTicketById(ticketId);
            if (ticket.getPassenger() == null
                    || !current.getPassengerId().equals(ticket.getPassenger().getPassengerId())) {
                System.out.println("You can only view your own tickets.");
                return;
            }
            Payment payment = paymentService.getPaymentByTicketId(ticket.getTicketId()).orElse(null);
            TicketPrinter.printTicket(ticket, payment);
        } catch (TicketNotFoundException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void bookingHistoryMenu(Passenger current) {
        System.out.println("\n--- Booking History ---");
        System.out.println("  1. All Bookings");
        System.out.println("  2. Current / Upcoming Bookings");
        System.out.println("  3. Previous Bookings");
        System.out.println("  4. Cancelled Tickets");
        System.out.println("  0. Back");

        int choice = InputUtil.readIntInRange("Select option: ", 0, 4);
        List<Ticket> tickets;
        switch (choice) {
            case 1:
                tickets = ticketService.getPassengerBookingHistory(current.getPassengerId());
                break;
            case 2:
                tickets = ticketService.getCurrentBookingsForPassenger(current.getPassengerId());
                break;
            case 3:
                tickets = ticketService.getPreviousBookingsForPassenger(current.getPassengerId());
                break;
            case 4:
                tickets = ticketService.getCancelledBookingsForPassenger(current.getPassengerId());
                break;
            case 0:
            default:
                return;
        }

        if (tickets.isEmpty()) {
            System.out.println("No bookings found for this filter.");
            return;
        }
        System.out.println();
        TicketPrinter.printTicketSummaryHeader();
        for (Ticket ticket : tickets) {
            TicketPrinter.printTicketSummaryRow(ticket);
        }
    }

    private void printTrainList(List<Train> trains) {
        if (trains.isEmpty()) {
            System.out.println("No matching trains found.");
            return;
        }
        System.out.println("\n--- Matching Trains (" + trains.size() + ") ---");
        for (Train train : trains) {
            System.out.println("  " + train);
        }
    }
}
