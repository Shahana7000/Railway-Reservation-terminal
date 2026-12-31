package com.shahana.railway.exception;

public class SeatNotAvailableException extends Exception {
    public SeatNotAvailableException() {
        super("No seat is currently available.");
    }

    public SeatNotAvailableException(String message) {
        super(message);
    }

    public SeatNotAvailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
