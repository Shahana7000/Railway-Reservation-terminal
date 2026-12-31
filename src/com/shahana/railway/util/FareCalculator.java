package com.shahana.railway.util;

import com.shahana.railway.enums.CoachType;
import com.shahana.railway.enums.TrainType;
import com.shahana.railway.model.Train;

public final class FareCalculator {

    private static final double FALLBACK_BASE_FARE = 100.0;

    private FareCalculator() {
        // Prevent instantiation
    }

    public static double calculateFare(Train train, CoachType coachType) {
        if (train == null) {
            throw new IllegalArgumentException("Train cannot be null.");
        }
        double baseFare = train.getFare();
        if (baseFare <= 0) {
            double distance = train.getDistanceKm();
            baseFare = distance > 0
                    ? distance * RailwayConstants.BASE_FARE_PER_KM
                    : FALLBACK_BASE_FARE;
        }
        double total = baseFare
                * getTrainTypeMultiplier(train.getTrainType())
                * getCoachMultiplier(coachType)
                + RailwayConstants.RESERVATION_CHARGE;
        return roundToTwoDecimals(total);
    }

    public static double calculateFare(double distanceKm, TrainType trainType, CoachType coachType) {
        if (!Double.isFinite(distanceKm) || distanceKm <= 0) {
            throw new IllegalArgumentException("Distance must be greater than 0.");
        }
        double baseFare = distanceKm * RailwayConstants.BASE_FARE_PER_KM;
        double total = baseFare
                * getTrainTypeMultiplier(trainType)
                * getCoachMultiplier(coachType)
                + RailwayConstants.RESERVATION_CHARGE;
        return roundToTwoDecimals(total);
    }

    public static double calculateCancellationFee(double fare) {
        if (!Double.isFinite(fare) || fare <= 0) {
            return 0.0;
        }
        return roundToTwoDecimals(fare * (RailwayConstants.CANCELLATION_FEE_PERCENT / 100.0));
    }

    public static double calculateRefundAmount(double fare) {
        if (!Double.isFinite(fare) || fare <= 0) {
            return 0.0;
        }
        double refund = fare - calculateCancellationFee(fare);
        return roundToTwoDecimals(Math.max(0.0, refund));
    }

    public static double getCoachMultiplier(CoachType coachType) {
        if (coachType == null) {
            return 1.0;
        }
        switch (coachType) {
            case GENERAL:
                return 0.6;
            case SLEEPER:
                return 1.0;
            case CHAIR_CAR:
                return 1.4;
            case AC_3_TIER:
                return 2.0;
            case AC_2_TIER:
                return 2.8;
            case AC_1_TIER:
                return 4.0;
            default:
                return 1.0;
        }
    }

    public static double getTrainTypeMultiplier(TrainType trainType) {
        if (trainType == null) {
            return 1.0;
        }
        switch (trainType) {
            case PASSENGER:
                return 0.85;
            case EXPRESS:
                return 1.0;
            case SUPERFAST:
                return 1.15;
            case SHATABDI:
                return 1.30;
            case RAJDHANI:
                return 1.40;
            case VANDE_BHARAT:
                return 1.60;
            default:
                return 1.0;
        }
    }

    private static double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
