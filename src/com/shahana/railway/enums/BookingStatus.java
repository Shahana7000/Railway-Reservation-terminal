package com.shahana.railway.enums;

public enum BookingStatus {
    CONFIRMED("Confirmed"),
    RAC("RAC"),
    WAITING_LIST("Waiting List"),
    PENDING("Pending"),
    PROCESSING("Processing"),
    CANCELLED("Cancelled");

    private final String displayName;

    BookingStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
