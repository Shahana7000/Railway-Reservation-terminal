package com.shahana.railway.data;

import com.shahana.railway.repository.CoachRepository;
import com.shahana.railway.repository.PassengerRepository;
import com.shahana.railway.repository.PaymentRepository;
import com.shahana.railway.repository.SeatRepository;
import com.shahana.railway.repository.StationRepository;
import com.shahana.railway.repository.TicketRepository;
import com.shahana.railway.repository.TrainRepository;

/**
 * Persistence hook for Version 3 (file storage / serialization).
 * Currently operates in-memory only and delegates initial seeding to DataInitializer.
 */
public class DataLoader {

    private final PassengerRepository passengerRepository;
    private final StationRepository stationRepository;
    private final TrainRepository trainRepository;
    private final CoachRepository coachRepository;
    private final SeatRepository seatRepository;
    private final TicketRepository ticketRepository;
    private final PaymentRepository paymentRepository;

    public DataLoader(
            PassengerRepository passengerRepository,
            StationRepository stationRepository,
            TrainRepository trainRepository,
            CoachRepository coachRepository,
            SeatRepository seatRepository,
            TicketRepository ticketRepository,
            PaymentRepository paymentRepository) {
        this.passengerRepository = passengerRepository;
        this.stationRepository = stationRepository;
        this.trainRepository = trainRepository;
        this.coachRepository = coachRepository;
        this.seatRepository = seatRepository;
        this.ticketRepository = ticketRepository;
        this.paymentRepository = paymentRepository;
    }

    /**
     * Loads persisted data into repositories on startup.
     *
     * @return true if saved data was loaded; false if DataInitializer should seed sample data
     */
    public boolean loadAll() {
        // Version 3: deserialize saved repository files here
        return hasSavedData();
    }

    /**
     * Saves repository state to disk on application exit.
     */
    public void saveAll() {
        // Version 3: serialize passenger, station, train, coach, seat, ticket, and payment data here
    }

    public boolean hasSavedData() {
        return passengerRepository.count() > 0
                || stationRepository.count() > 0
                || trainRepository.count() > 0
                || coachRepository.count() > 0
                || seatRepository.count() > 0
                || ticketRepository.count() > 0
                || paymentRepository.count() > 0;
    }
}
