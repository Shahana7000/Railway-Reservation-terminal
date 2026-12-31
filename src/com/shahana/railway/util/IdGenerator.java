package com.shahana.railway.util;

import java.util.concurrent.atomic.AtomicLong;

public final class IdGenerator {

    private static final AtomicLong PASSENGER_SEQ = new AtomicLong(1000);
    private static final AtomicLong ADMIN_SEQ = new AtomicLong(100);
    private static final AtomicLong TRAIN_SEQ = new AtomicLong(1000);
    private static final AtomicLong COACH_SEQ = new AtomicLong(1000);
    private static final AtomicLong SEAT_SEQ = new AtomicLong(1000);
    private static final AtomicLong STATION_SEQ = new AtomicLong(1000);
    private static final AtomicLong TICKET_SEQ = new AtomicLong(10000);
    private static final AtomicLong PAYMENT_SEQ = new AtomicLong(10000);

    private IdGenerator() {
        // Prevent instantiation
    }

    public static String nextPassengerId() {
        return format(RailwayConstants.PASSENGER_ID_PREFIX, PASSENGER_SEQ);
    }

    public static String nextAdminId() {
        return format(RailwayConstants.ADMIN_ID_PREFIX, ADMIN_SEQ);
    }

    public static String nextTrainId() {
        return format(RailwayConstants.TRAIN_ID_PREFIX, TRAIN_SEQ);
    }

    public static String nextCoachId() {
        return format(RailwayConstants.COACH_ID_PREFIX, COACH_SEQ);
    }

    public static String nextSeatId() {
        return format(RailwayConstants.SEAT_ID_PREFIX, SEAT_SEQ);
    }

    public static String nextStationId() {
        return format(RailwayConstants.STATION_ID_PREFIX, STATION_SEQ);
    }

    public static String nextTicketId() {
        return format(RailwayConstants.TICKET_ID_PREFIX, TICKET_SEQ);
    }

    public static String nextPaymentId() {
        return format(RailwayConstants.PAYMENT_ID_PREFIX, PAYMENT_SEQ);
    }

    private static String format(String prefix, AtomicLong sequence) {
        return prefix + "-" + sequence.incrementAndGet();
    }
}
