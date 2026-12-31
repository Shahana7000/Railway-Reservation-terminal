package com.shahana.railway.service;

import com.shahana.railway.enums.Gender;
import com.shahana.railway.exception.DuplicatePassengerException;
import com.shahana.railway.exception.PassengerNotFoundException;
import com.shahana.railway.model.Passenger;
import com.shahana.railway.repository.PassengerRepository;
import com.shahana.railway.util.RailwayConstants;
import com.shahana.railway.util.ValidationUtil;

import java.util.List;

public class PassengerService {

    private final PassengerRepository passengerRepository;

    public PassengerService(PassengerRepository passengerRepository) {
        this.passengerRepository = passengerRepository;
    }

    public Passenger getPassengerById(String passengerId) throws PassengerNotFoundException {
        return passengerRepository.findById(passengerId)
                .orElseThrow(() -> new PassengerNotFoundException("Passenger not found with ID: " + passengerId));
    }

    public Passenger getPassengerByEmail(String email) throws PassengerNotFoundException {
        return passengerRepository.findByEmail(email)
                .orElseThrow(() -> new PassengerNotFoundException("Passenger not found with email: " + email));
    }

    public List<Passenger> getAllPassengers() {
        return passengerRepository.findAll();
    }

    public Passenger updateProfile(
            String passengerId,
            String name,
            int age,
            Gender gender,
            String phone,
            String email) throws PassengerNotFoundException, DuplicatePassengerException {
        Passenger passenger = getPassengerById(passengerId);

        if (!ValidationUtil.isValidName(name)) {
            throw new IllegalArgumentException("Invalid name. Use at least 2 alphabetic characters.");
        }
        if (!ValidationUtil.isValidAge(age)) {
            throw new IllegalArgumentException(
                    "Age must be between " + RailwayConstants.MIN_PASSENGER_AGE
                            + " and " + RailwayConstants.MAX_PASSENGER_AGE + ".");
        }
        if (gender == null) {
            throw new IllegalArgumentException("Gender cannot be null.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new IllegalArgumentException(
                    "Phone number must be exactly " + RailwayConstants.PHONE_NUMBER_LENGTH + " digits.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email address.");
        }

        String normalizedEmail = email.trim().toLowerCase();
        String normalizedPhone = phone.trim();

        boolean emailChanged = passenger.getEmail() == null
                || !passenger.getEmail().trim().toLowerCase().equals(normalizedEmail);
        if (emailChanged && passengerRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicatePassengerException("Email is already used by another passenger: " + normalizedEmail);
        }

        boolean phoneChanged = passenger.getPhone() == null
                || !passenger.getPhone().trim().equals(normalizedPhone);
        if (phoneChanged && passengerRepository.existsByPhone(normalizedPhone)) {
            throw new DuplicatePassengerException("Phone number is already used by another passenger: " + normalizedPhone);
        }

        // Remove old indexes via repository update before mutating fields
        Passenger updated = new Passenger(
                passenger.getPassengerId(),
                name.trim(),
                age,
                gender,
                normalizedPhone,
                normalizedEmail,
                passenger.getPassword());
        updated.setRole(passenger.getRole());

        return passengerRepository.update(updated);
    }

    public void deletePassenger(String passengerId) throws PassengerNotFoundException {
        if (!passengerRepository.deleteById(passengerId)) {
            throw new PassengerNotFoundException("Passenger not found with ID: " + passengerId);
        }
    }

    public int getTotalPassengers() {
        return passengerRepository.count();
    }
}
