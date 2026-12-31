package com.shahana.railway.util;

import java.time.LocalDate;
import java.util.regex.Pattern;

public final class ValidationUtil {

    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{" + RailwayConstants.PHONE_NUMBER_LENGTH + "}$");
    private static final Pattern TRAIN_NUMBER_PATTERN = Pattern.compile("^\\d{" + RailwayConstants.TRAIN_NUMBER_LENGTH + "}$");
    private static final Pattern STATION_CODE_PATTERN = Pattern.compile("^[A-Za-z]{2,5}$");

    private ValidationUtil() {
        // Prevent instantiation
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static String normalizeText(String value) {
        return value == null ? "" : value.trim();
    }

    public static boolean isValidName(String name) {
        return isNotBlank(name) && NAME_PATTERN.matcher(name.trim()).matches();
    }

    public static boolean isValidEmail(String email) {
        return isNotBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return isNotBlank(phone) && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidAge(int age) {
        return age >= RailwayConstants.MIN_PASSENGER_AGE && age <= RailwayConstants.MAX_PASSENGER_AGE;
    }

    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < RailwayConstants.MIN_PASSWORD_LENGTH) {
            return false;
        }
        for (int i = 0; i < password.length(); i++) {
            if (Character.isWhitespace(password.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidTrainNumber(String trainNumber) {
        return isNotBlank(trainNumber) && TRAIN_NUMBER_PATTERN.matcher(trainNumber.trim()).matches();
    }

    public static boolean isValidStationCode(String code) {
        return isNotBlank(code) && STATION_CODE_PATTERN.matcher(code.trim()).matches();
    }

    public static boolean isValidFare(double fare) {
        return Double.isFinite(fare) && fare > 0;
    }

    public static boolean isValidPositiveInt(int value) {
        return value > 0;
    }

    public static boolean isValidJourneyDate(String dateText) {
        if (!DateUtil.isValidDate(dateText)) {
            return false;
        }
        LocalDate journeyDate = DateUtil.parseDate(dateText);
        return DateUtil.isWithinBookingWindow(journeyDate);
    }

    public static boolean isValidTime(String timeText) {
        return DateUtil.isValidTime(timeText);
    }
}
