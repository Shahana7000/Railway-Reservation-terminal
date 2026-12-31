package com.shahana.railway.service;

import com.shahana.railway.enums.CoachType;
import com.shahana.railway.enums.SeatStatus;
import com.shahana.railway.enums.SeatType;
import com.shahana.railway.exception.SeatNotAvailableException;
import com.shahana.railway.model.Coach;
import com.shahana.railway.model.Seat;
import com.shahana.railway.repository.CoachRepository;
import com.shahana.railway.repository.SeatRepository;
import com.shahana.railway.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;

public class SeatService {

    private final SeatRepository seatRepository;
    private final CoachRepository coachRepository;

    public SeatService(SeatRepository seatRepository, CoachRepository coachRepository) {
        this.seatRepository = seatRepository;
        this.coachRepository = coachRepository;
    }

    public List<Seat> generateSeatsForCoach(Coach coach) {
        if (coach == null) {
            throw new IllegalArgumentException("Coach cannot be null.");
        }
        List<Seat> createdSeats = new ArrayList<>();
        for (int seatNumber = 1; seatNumber <= coach.getTotalSeats(); seatNumber++) {
            SeatType seatType = determineSeatType(coach.getCoachType(), seatNumber);
            Seat seat = new Seat(
                    IdGenerator.nextSeatId(),
                    seatNumber,
                    coach,
                    seatType,
                    SeatStatus.AVAILABLE);
            coach.addSeat(seat);
            seatRepository.save(seat);
            createdSeats.add(seat);
        }
        coach.recalculateAvailableSeats();
        coachRepository.update(coach);
        return createdSeats;
    }

    public List<Seat> getSeatsByCoach(String coachId) {
        return seatRepository.findByCoachId(coachId);
    }

    public List<Seat> getAvailableSeatsByCoach(String coachId) {
        return seatRepository.findAvailableByCoachId(coachId);
    }

    public List<Seat> getAvailableSeatsByTrain(String trainNumber) {
        List<Seat> availableSeats = new ArrayList<>();
        for (Coach coach : coachRepository.findByTrainNumber(trainNumber)) {
            availableSeats.addAll(seatRepository.findAvailableByCoachId(coach.getCoachId()));
        }
        return availableSeats;
    }

    public List<Seat> getAvailableSeatsByTrainAndCoachType(String trainNumber, CoachType coachType) {
        List<Seat> availableSeats = new ArrayList<>();
        for (Coach coach : coachRepository.findByTrainNumberAndType(trainNumber, coachType)) {
            availableSeats.addAll(seatRepository.findAvailableByCoachId(coach.getCoachId()));
        }
        return availableSeats;
    }

    public int countAvailableSeatsByTrain(String trainNumber) {
        int count = 0;
        for (Coach coach : coachRepository.findByTrainNumber(trainNumber)) {
            count += coach.getAvailableSeats();
        }
        return count;
    }

    public int countAvailableSeatsByTrainAndCoachType(String trainNumber, CoachType coachType) {
        int count = 0;
        for (Coach coach : coachRepository.findByTrainNumberAndType(trainNumber, coachType)) {
            count += coach.getAvailableSeats();
        }
        return count;
    }

    public Seat allocateSeat(String trainNumber, CoachType coachType, SeatType preferredSeatType)
            throws SeatNotAvailableException {
        List<Coach> coaches = coachRepository.findByTrainNumberAndType(trainNumber, coachType);
        if (coaches.isEmpty()) {
            throw new SeatNotAvailableException(
                    "No " + coachType + " coaches found on train " + trainNumber + ".");
        }

        // First try matching the passenger's seat preference
        if (preferredSeatType != null) {
            for (Coach coach : coaches) {
                List<Seat> matching = seatRepository
                        .findAvailableByCoachIdAndSeatType(coach.getCoachId(), preferredSeatType);
                if (!matching.isEmpty()) {
                    return markSeatBooked(matching.get(0));
                }
            }
        }

        // Fallback to any available seat in the requested coach type
        for (Coach coach : coaches) {
            List<Seat> available = seatRepository.findAvailableByCoachId(coach.getCoachId());
            if (!available.isEmpty()) {
                return markSeatBooked(available.get(0));
            }
        }

        throw new SeatNotAvailableException(
                "No available " + coachType + " seats on train " + trainNumber + ".");
    }

    public Seat allocateSpecificSeat(Seat seat) throws SeatNotAvailableException {
        if (seat == null || !seat.isAvailable()) {
            throw new SeatNotAvailableException("Requested seat is not available.");
        }
        return markSeatBooked(seat);
    }

    public void releaseSeat(Seat seat) {
        if (seat == null || seat.isAvailable()) {
            return;
        }
        seat.setSeatStatus(SeatStatus.AVAILABLE);
        seatRepository.update(seat);
        Coach coach = seat.getCoach();
        if (coach != null) {
            coach.incrementAvailableSeats();
            coachRepository.update(coach);
        }
    }

    public int countTotalSeatsByStatus(SeatStatus status) {
        return seatRepository.countByStatus(status);
    }

    private Seat markSeatBooked(Seat seat) {
        seat.setSeatStatus(SeatStatus.BOOKED);
        seatRepository.update(seat);
        Coach coach = seat.getCoach();
        if (coach != null) {
            coach.decrementAvailableSeats();
            coachRepository.update(coach);
        }
        return seat;
    }

    private SeatType determineSeatType(CoachType coachType, int seatNumber) {
        if (coachType == CoachType.CHAIR_CAR || coachType == CoachType.GENERAL) {
            return seatNumber % 2 == 1 ? SeatType.WINDOW : SeatType.AISLE;
        }
        int position = seatNumber % 8;
        switch (position) {
            case 1:
            case 4:
                return SeatType.LOWER;
            case 2:
            case 5:
                return SeatType.MIDDLE;
            case 3:
            case 6:
                return SeatType.UPPER;
            case 7:
                return SeatType.SIDE_LOWER;
            default:
                return SeatType.SIDE_UPPER;
        }
    }
}
