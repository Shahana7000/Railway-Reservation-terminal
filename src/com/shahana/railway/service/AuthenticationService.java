package com.shahana.railway.service;

import com.shahana.railway.enums.Gender;
import com.shahana.railway.enums.UserRole;
import com.shahana.railway.exception.AuthenticationException;
import com.shahana.railway.exception.DuplicatePassengerException;
import com.shahana.railway.exception.PassengerNotFoundException;
import com.shahana.railway.model.Admin;
import com.shahana.railway.model.Passenger;
import com.shahana.railway.repository.PassengerRepository;
import com.shahana.railway.util.IdGenerator;
import com.shahana.railway.util.RailwayConstants;
import com.shahana.railway.util.ValidationUtil;

import java.util.ArrayList;
import java.util.List;

public class AuthenticationService {

    private final PassengerRepository passengerRepository;
    private final List<Admin> admins = new ArrayList<>();

    private Admin currentAdmin;
    private Passenger currentPassenger;
    private UserRole currentRole;

    public AuthenticationService(PassengerRepository passengerRepository) {
        this.passengerRepository = passengerRepository;
    }

    public Admin registerAdmin(Admin admin) throws AuthenticationException {
        if (admin == null || !ValidationUtil.isValidEmail(admin.getEmail())) {
            throw new AuthenticationException("Invalid admin details.");
        }
        if (!ValidationUtil.isValidPassword(admin.getPassword())) {
            throw new AuthenticationException(
                    "Password must be at least " + RailwayConstants.MIN_PASSWORD_LENGTH
                            + " characters with no spaces.");
        }
        String normalizedEmail = admin.getEmail().trim().toLowerCase();
        for (Admin existing : admins) {
            if (existing.getEmail() != null && existing.getEmail().trim().toLowerCase().equals(normalizedEmail)) {
                throw new AuthenticationException("An admin account with this email already exists.");
            }
        }
        if (admin.getAdminId() == null || admin.getAdminId().trim().isEmpty()) {
            admin.setAdminId(IdGenerator.nextAdminId());
        }
        admin.setEmail(normalizedEmail);
        admin.setRole(UserRole.ADMIN);
        admins.add(admin);
        return admin;
    }

    public Passenger registerPassenger(
            String name,
            int age,
            Gender gender,
            String phone,
            String email,
            String password) throws DuplicatePassengerException, AuthenticationException {
        validatePassengerInput(name, age, gender, phone, email, password);

        String normalizedEmail = email.trim().toLowerCase();
        String normalizedPhone = phone.trim();

        if (passengerRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicatePassengerException("Email is already registered: " + normalizedEmail);
        }
        if (passengerRepository.existsByPhone(normalizedPhone)) {
            throw new DuplicatePassengerException("Phone number is already registered: " + normalizedPhone);
        }

        Passenger passenger = new Passenger(
                IdGenerator.nextPassengerId(),
                name.trim(),
                age,
                gender,
                normalizedPhone,
                normalizedEmail,
                password);
        return passengerRepository.save(passenger);
    }

    public Admin loginAdmin(String email, String password) throws AuthenticationException {
        if (!ValidationUtil.isNotBlank(email) || !ValidationUtil.isNotBlank(password)) {
            throw new AuthenticationException("Email and password are required.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        for (Admin admin : admins) {
            if (admin.getEmail() != null
                    && admin.getEmail().trim().toLowerCase().equals(normalizedEmail)
                    && password.equals(admin.getPassword())) {
                logout();
                this.currentAdmin = admin;
                this.currentRole = UserRole.ADMIN;
                return admin;
            }
        }
        throw new AuthenticationException("Invalid admin email or password.");
    }

    public Passenger loginPassenger(String email, String password) throws AuthenticationException {
        if (!ValidationUtil.isNotBlank(email) || !ValidationUtil.isNotBlank(password)) {
            throw new AuthenticationException("Email and password are required.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        Passenger passenger = passengerRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new AuthenticationException("Invalid passenger email or password."));

        if (!password.equals(passenger.getPassword())) {
            throw new AuthenticationException("Invalid passenger email or password.");
        }
        logout();
        this.currentPassenger = passenger;
        this.currentRole = UserRole.PASSENGER;
        return passenger;
    }

    public void logout() {
        this.currentAdmin = null;
        this.currentPassenger = null;
        this.currentRole = null;
    }

    public void changePassengerPassword(String passengerId, String oldPassword, String newPassword)
            throws PassengerNotFoundException, AuthenticationException {
        Passenger passenger = passengerRepository.findById(passengerId)
                .orElseThrow(() -> new PassengerNotFoundException("Passenger not found: " + passengerId));

        if (oldPassword == null || !oldPassword.equals(passenger.getPassword())) {
            throw new AuthenticationException("Current password is incorrect.");
        }
        if (!ValidationUtil.isValidPassword(newPassword)) {
            throw new AuthenticationException(
                    "New password must be at least " + RailwayConstants.MIN_PASSWORD_LENGTH
                            + " characters with no spaces.");
        }
        passenger.setPassword(newPassword);
        passengerRepository.update(passenger);
    }

    public Admin getCurrentAdmin() {
        return currentAdmin;
    }

    public Passenger getCurrentPassenger() {
        return currentPassenger;
    }

    public void refreshCurrentPassenger(Passenger updatedPassenger) {
        if (updatedPassenger != null
                && currentPassenger != null
                && updatedPassenger.getPassengerId() != null
                && updatedPassenger.getPassengerId().equals(currentPassenger.getPassengerId())) {
            this.currentPassenger = updatedPassenger;
        }
    }

    public UserRole getCurrentRole() {
        return currentRole;
    }

    public boolean isLoggedIn() {
        return currentRole != null;
    }

    public boolean isAdminLoggedIn() {
        return currentRole == UserRole.ADMIN && currentAdmin != null;
    }

    public boolean isPassengerLoggedIn() {
        return currentRole == UserRole.PASSENGER && currentPassenger != null;
    }

    private void validatePassengerInput(
            String name,
            int age,
            Gender gender,
            String phone,
            String email,
            String password) throws AuthenticationException {
        if (!ValidationUtil.isValidName(name)) {
            throw new AuthenticationException("Invalid name. Use at least 2 alphabetic characters.");
        }
        if (!ValidationUtil.isValidAge(age)) {
            throw new AuthenticationException(
                    "Age must be between " + RailwayConstants.MIN_PASSENGER_AGE
                            + " and " + RailwayConstants.MAX_PASSENGER_AGE + ".");
        }
        if (gender == null) {
            throw new AuthenticationException("Gender is required.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new AuthenticationException(
                    "Phone number must be exactly " + RailwayConstants.PHONE_NUMBER_LENGTH + " digits.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new AuthenticationException("Invalid email address.");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new AuthenticationException(
                    "Password must be at least " + RailwayConstants.MIN_PASSWORD_LENGTH
                            + " characters with no spaces.");
        }
    }
}
