package com.shahana.railway.menu;

import com.shahana.railway.enums.Gender;
import com.shahana.railway.exception.AuthenticationException;
import com.shahana.railway.exception.DuplicatePassengerException;
import com.shahana.railway.model.Admin;
import com.shahana.railway.model.Passenger;
import com.shahana.railway.service.AuthenticationService;
import com.shahana.railway.util.InputUtil;
import com.shahana.railway.util.RailwayConstants;

public class MainMenu {

    private final AuthenticationService authenticationService;
    private final AdminMenu adminMenu;
    private final PassengerMenu passengerMenu;

    public MainMenu(
            AuthenticationService authenticationService,
            AdminMenu adminMenu,
            PassengerMenu passengerMenu) {
        this.authenticationService = authenticationService;
        this.adminMenu = adminMenu;
        this.passengerMenu = passengerMenu;
    }

    public void start() {
        System.out.println("====================================================");
        System.out.println("   " + RailwayConstants.APP_NAME);
        System.out.println("====================================================");

        while (true) {
            System.out.println("\n================= MAIN MENU ==================");
            System.out.println("  1. Admin Login");
            System.out.println("  2. Passenger Login");
            System.out.println("  3. Passenger Registration");
            System.out.println("  0. Exit");
            System.out.println("==============================================");

            int choice = InputUtil.readIntInRange("Enter choice: ", 0, 3);
            switch (choice) {
                case 1:
                    handleAdminLogin();
                    break;
                case 2:
                    handlePassengerLogin();
                    break;
                case 3:
                    handlePassengerRegistration();
                    break;
                case 0:
                    System.out.println("Thank you for using " + RailwayConstants.APP_NAME + ". Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void handleAdminLogin() {
        System.out.println("\n--- Admin Login ---");
        String email = InputUtil.readNonEmptyString("Email: ");
        String password = InputUtil.readPassword("Password: ");
        try {
            Admin admin = authenticationService.loginAdmin(email, password);
            System.out.println("Login successful. Welcome, " + admin.getName() + "!");
            adminMenu.show();
        } catch (AuthenticationException ex) {
            System.out.println("Login failed: " + ex.getMessage());
            InputUtil.pressEnterToContinue();
        }
    }

    private void handlePassengerLogin() {
        System.out.println("\n--- Passenger Login ---");
        String email = InputUtil.readNonEmptyString("Email: ");
        String password = InputUtil.readPassword("Password: ");
        try {
            Passenger passenger = authenticationService.loginPassenger(email, password);
            System.out.println("Login successful. Welcome, " + passenger.getName() + "!");
            passengerMenu.show();
        } catch (AuthenticationException ex) {
            System.out.println("Login failed: " + ex.getMessage());
            InputUtil.pressEnterToContinue();
        }
    }

    private void handlePassengerRegistration() {
        System.out.println("\n--- Passenger Registration ---");
        String name = InputUtil.readNonEmptyString("Full Name: ");
        int age = InputUtil.readIntInRange(
                "Age: ", RailwayConstants.MIN_PASSENGER_AGE, RailwayConstants.MAX_PASSENGER_AGE);
        Gender gender = InputUtil.readEnum("Select Gender:", Gender.class);
        String phone = InputUtil.readNonEmptyString("Phone (" + RailwayConstants.PHONE_NUMBER_LENGTH + " digits): ");
        String email = InputUtil.readNonEmptyString("Email: ");
        String password = InputUtil.readPassword(
                "Password (min " + RailwayConstants.MIN_PASSWORD_LENGTH + " chars, no spaces): ");

        try {
            Passenger passenger = authenticationService.registerPassenger(
                    name, age, gender, phone, email, password);
            System.out.println("Registration successful!");
            System.out.println("Your Passenger ID is: " + passenger.getPassengerId());
            System.out.println("You can now log in using your email and password.");
        } catch (DuplicatePassengerException | AuthenticationException ex) {
            System.out.println("Registration failed: " + ex.getMessage());
        }
        InputUtil.pressEnterToContinue();
    }
}
