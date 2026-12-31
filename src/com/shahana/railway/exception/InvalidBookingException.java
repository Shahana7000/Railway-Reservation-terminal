package com.shahana.railway.exception;

public class InvalidBookingException extends Exception {
    public InvalidBookingException() {
        super("Invalid booking request.");
    }

    public InvalidBookingException(String message) {
        super(message);
    }

    public InvalidBookingException(String message, Throwable cause) {
        super(message, cause);
    }
}
