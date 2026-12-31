package com.shahana.railway.repository;

import com.shahana.railway.model.Passenger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class PassengerRepository {

    private final List<Passenger> passengers = new ArrayList<>();
    private final Map<String, Passenger> passengersById = new HashMap<>();
    private final Map<String, Passenger> passengersByEmail = new HashMap<>();
    private final Set<String> registeredEmails = new HashSet<>();
    private final Set<String> registeredPhones = new HashSet<>();

    public Passenger save(Passenger passenger) {
        if (passenger == null || passenger.getPassengerId() == null) {
            throw new IllegalArgumentException("Passenger and passengerId cannot be null.");
        }
        if (passengersById.containsKey(passenger.getPassengerId())) {
            return update(passenger);
        }
        passengers.add(passenger);
        indexPassenger(passenger);
        return passenger;
    }

    public Passenger update(Passenger passenger) {
        if (passenger == null || passenger.getPassengerId() == null) {
            throw new IllegalArgumentException("Passenger and passengerId cannot be null.");
        }
        Passenger existing = passengersById.get(passenger.getPassengerId());
        if (existing == null) {
            return save(passenger);
        }

        removeSecondaryIndexes(existing);

        int listIndex = passengers.indexOf(existing);
        if (listIndex >= 0) {
            passengers.set(listIndex, passenger);
        } else {
            passengers.add(passenger);
        }
        indexPassenger(passenger);
        return passenger;
    }

    public Optional<Passenger> findById(String passengerId) {
        if (passengerId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(passengersById.get(passengerId.trim()));
    }

    public Optional<Passenger> findByEmail(String email) {
        String key = normalizeEmail(email);
        if (key == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(passengersByEmail.get(key));
    }

    public Optional<Passenger> findByPhone(String phone) {
        String normalized = normalizePhone(phone);
        if (normalized == null) {
            return Optional.empty();
        }
        for (Passenger passenger : passengers) {
            if (normalized.equals(normalizePhone(passenger.getPhone()))) {
                return Optional.of(passenger);
            }
        }
        return Optional.empty();
    }

    public List<Passenger> findAll() {
        return new ArrayList<>(passengers);
    }

    public boolean existsByEmail(String email) {
        String key = normalizeEmail(email);
        return key != null && registeredEmails.contains(key);
    }

    public boolean existsByPhone(String phone) {
        String key = normalizePhone(phone);
        return key != null && registeredPhones.contains(key);
    }

    public boolean deleteById(String passengerId) {
        if (passengerId == null) {
            return false;
        }
        Passenger removed = passengersById.remove(passengerId.trim());
        if (removed == null) {
            return false;
        }
        passengers.remove(removed);
        removeSecondaryIndexes(removed);
        return true;
    }

    public int count() {
        return passengers.size();
    }

    private void indexPassenger(Passenger passenger) {
        passengersById.put(passenger.getPassengerId(), passenger);
        String emailKey = normalizeEmail(passenger.getEmail());
        if (emailKey != null) {
            passengersByEmail.put(emailKey, passenger);
            registeredEmails.add(emailKey);
        }
        String phoneKey = normalizePhone(passenger.getPhone());
        if (phoneKey != null) {
            registeredPhones.add(phoneKey);
        }
    }

    private void removeSecondaryIndexes(Passenger passenger) {
        String emailKey = normalizeEmail(passenger.getEmail());
        if (emailKey != null) {
            passengersByEmail.remove(emailKey);
            registeredEmails.remove(emailKey);
        }
        String phoneKey = normalizePhone(passenger.getPhone());
        if (phoneKey != null) {
            registeredPhones.remove(phoneKey);
        }
    }

    private String normalizeEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        return email.trim().toLowerCase();
    }

    private String normalizePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        return phone.trim();
    }
}
