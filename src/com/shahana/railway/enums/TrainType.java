package com.shahana.railway.enums;

public enum TrainType {
    EXPRESS("Express"),
    SUPERFAST("Superfast"),
    PASSENGER("Passenger"),
    RAJDHANI("Rajdhani"),
    SHATABDI("Shatabdi"),
    VANDE_BHARAT("Vande Bharat");

    private final String displayName;

    TrainType(String displayName) {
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
