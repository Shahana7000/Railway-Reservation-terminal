package com.shahana.railway.enums;

public enum CoachType {
    GENERAL("General"),
    SLEEPER("Sleeper"),
    AC_3_TIER("AC 3-Tier"),
    AC_2_TIER("AC 2-Tier"),
    AC_1_TIER("AC 1-Tier"),
    CHAIR_CAR("Chair Car");

    private final String displayName;

    CoachType(String displayName) {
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
