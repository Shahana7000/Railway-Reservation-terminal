package com.shahana.railway.repository;

import com.shahana.railway.enums.SeatStatus;
import com.shahana.railway.enums.SeatType;
import com.shahana.railway.model.Seat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class SeatRepository {

    private final List<Seat> seats = new ArrayList<>();
    private final Map<String, Seat> seatsById = new HashMap<>();

    public Seat save(Seat seat) {
        if (seat == null || seat.getSeatId() == null) {
            throw new IllegalArgumentException("Seat and seatId cannot be null.");
        }
        if (seatsById.containsKey(seat.getSeatId())) {
            return update(seat);
        }
        seats.add(seat);
        seatsById.put(seat.getSeatId(), seat);
        return seat;
    }

    public void saveAll(List<Seat> seatList) {
        if (seatList == null) {
            return;
        }
        for (Seat seat : seatList) {
            save(seat);
        }
    }

    public Seat update(Seat seat) {
        if (seat == null || seat.getSeatId() == null) {
            throw new IllegalArgumentException("Seat and seatId cannot be null.");
        }
        Seat existing = seatsById.get(seat.getSeatId());
        if (existing == null) {
            return save(seat);
        }
        int index = seats.indexOf(existing);
        if (index >= 0) {
            seats.set(index, seat);
        } else {
            seats.add(seat);
        }
        seatsById.put(seat.getSeatId(), seat);
        return seat;
    }

    public Optional<Seat> findById(String seatId) {
        if (seatId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(seatsById.get(seatId.trim()));
    }

    public List<Seat> findByCoachId(String coachId) {
        List<Seat> results = new ArrayList<>();
        if (coachId == null) {
            return results;
        }
        String key = coachId.trim();
        for (Seat seat : seats) {
            if (belongsToCoach(seat, key)) {
                results.add(seat);
            }
        }
        return results;
    }

    public Optional<Seat> findByCoachIdAndSeatNumber(String coachId, int seatNumber) {
        if (coachId == null) {
            return Optional.empty();
        }
        String key = coachId.trim();
        for (Seat seat : seats) {
            if (belongsToCoach(seat, key) && seat.getSeatNumber() == seatNumber) {
                return Optional.of(seat);
            }
        }
        return Optional.empty();
    }

    public List<Seat> findAvailableByCoachId(String coachId) {
        List<Seat> results = new ArrayList<>();
        if (coachId == null) {
            return results;
        }
        String key = coachId.trim();
        for (Seat seat : seats) {
            if (belongsToCoach(seat, key) && seat.isAvailable()) {
                results.add(seat);
            }
        }
        return results;
    }

    public List<Seat> findAvailableByCoachIdAndSeatType(String coachId, SeatType seatType) {
        List<Seat> results = new ArrayList<>();
        if (coachId == null || seatType == null) {
            return results;
        }
        String key = coachId.trim();
        for (Seat seat : seats) {
            if (belongsToCoach(seat, key) && seat.isAvailable() && seat.getSeatType() == seatType) {
                results.add(seat);
            }
        }
        return results;
    }

    public List<Seat> findByStatus(SeatStatus status) {
        List<Seat> results = new ArrayList<>();
        if (status == null) {
            return results;
        }
        for (Seat seat : seats) {
            if (seat.getSeatStatus() == status) {
                results.add(seat);
            }
        }
        return results;
    }

    public int countByStatus(SeatStatus status) {
        if (status == null) {
            return 0;
        }
        int total = 0;
        for (Seat seat : seats) {
            if (seat.getSeatStatus() == status) {
                total++;
            }
        }
        return total;
    }

    public List<Seat> findAll() {
        return new ArrayList<>(seats);
    }

    public boolean deleteById(String seatId) {
        if (seatId == null) {
            return false;
        }
        Seat removed = seatsById.remove(seatId.trim());
        if (removed == null) {
            return false;
        }
        seats.remove(removed);
        return true;
    }

    public int deleteByCoachId(String coachId) {
        if (coachId == null) {
            return 0;
        }
        String key = coachId.trim();
        int removedCount = 0;
        Iterator<Seat> iterator = seats.iterator();
        while (iterator.hasNext()) {
            Seat seat = iterator.next();
            if (belongsToCoach(seat, key)) {
                iterator.remove();
                seatsById.remove(seat.getSeatId());
                removedCount++;
            }
        }
        return removedCount;
    }

    public int count() {
        return seats.size();
    }

    private boolean belongsToCoach(Seat seat, String coachId) {
        return seat.getCoach() != null && coachId.equals(seat.getCoach().getCoachId());
    }
}
