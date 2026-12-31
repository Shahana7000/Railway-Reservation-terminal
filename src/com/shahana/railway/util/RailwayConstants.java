package com.shahana.railway.util;

public final class RailwayConstants {

    public static final String APP_NAME = "Railway Reservation Management System";
    public static final String CURRENCY_SYMBOL = "Rs.";

    // Date and time formats (displayed to users)
    public static final String DATE_PATTERN = "dd-MM-yyyy";
    public static final String TIME_PATTERN = "HH:mm";
    public static final String DATE_TIME_PATTERN = "dd-MM-yyyy HH:mm:ss";

    // ID prefixes
    public static final String PASSENGER_ID_PREFIX = "PSG";
    public static final String ADMIN_ID_PREFIX = "ADM";
    public static final String TRAIN_ID_PREFIX = "TRN";
    public static final String COACH_ID_PREFIX = "CCH";
    public static final String SEAT_ID_PREFIX = "ST";
    public static final String STATION_ID_PREFIX = "STN";
    public static final String TICKET_ID_PREFIX = "TKT";
    public static final String PAYMENT_ID_PREFIX = "PAY";

    // Validation limits
    public static final int MIN_PASSENGER_AGE = 1;
    public static final int MAX_PASSENGER_AGE = 120;
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int TRAIN_NUMBER_LENGTH = 5;
    public static final int PHONE_NUMBER_LENGTH = 10;

    // Booking rules
    public static final int MAX_TICKETS_PER_BOOKING = 6;
    public static final int MAX_ADVANCE_BOOKING_DAYS = 120;
    public static final int MAX_RAC_COUNT = 10;
    public static final int MAX_WAITING_LIST_COUNT = 20;

    // Fare defaults
    public static final double BASE_FARE_PER_KM = 0.50;
    public static final double RESERVATION_CHARGE = 20.0;
    public static final double CANCELLATION_FEE_PERCENT = 10.0;

    private RailwayConstants() {
        // Prevent instantiation
    }
}
