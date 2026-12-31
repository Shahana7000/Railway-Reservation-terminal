package com.shahana.railway.enums;

public enum SeatType {
    LOWER("Lower Berth"),
    MIDDLE("Middle Berth"),
    UPPER("Upper Berth"),
    SIDE_LOWER("Side Lower"),
    SIDE_UPPER("Side Upper"),
    WINDOW("Window"),
    AISLE("Aisle");

    private final String displayName;

    SeatType(String displayName) {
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
