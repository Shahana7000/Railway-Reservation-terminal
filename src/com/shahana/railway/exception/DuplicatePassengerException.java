package com.shahana.railway.exception;

public class DuplicatePassengerException extends Exception {
    public DuplicatePassengerException() {
        super("Passenger already exists.");
    }

    public DuplicatePassengerException(String message) {
        super(message);
    }

    public DuplicatePassengerException(String message, Throwable cause) {
        super(message, cause);
    }
}
