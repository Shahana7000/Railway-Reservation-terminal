package com.shahana.railway.exception;

public class TicketNotFoundException extends Exception {
    public TicketNotFoundException() {
        super("Ticket not found.");
    }

    public TicketNotFoundException(String message) {
        super(message);
    }

    public TicketNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
