package com.shahana.railway.exception;

public class DuplicateTrainException extends Exception {
    public DuplicateTrainException() {
        super("Train already exists.");
    }

    public DuplicateTrainException(String message) {
        super(message);
    }

    public DuplicateTrainException(String message, Throwable cause) {
        super(message, cause);
    }
}
