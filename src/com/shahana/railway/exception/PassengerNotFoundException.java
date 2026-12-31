package com.shahana.railway.exception;

public class PassengerNotFoundException extends Exception {
    public PassengerNotFoundException() {
        super("Passenger not found.");
    }

    public PassengerNotFoundException(String message) {
        super(message);
    }

    public PassengerNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
