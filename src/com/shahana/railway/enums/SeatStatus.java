package com.shahana.railway.enums;

public enum SeatStatus {
    AVAILABLE("Available"),
    BOOKED("Booked"),
    RAC("RAC"),
    RESERVED("Reserved");

    private final String displayName;

    SeatStatus(String displayName) {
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
