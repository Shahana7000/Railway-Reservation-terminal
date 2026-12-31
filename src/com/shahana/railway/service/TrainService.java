package com.shahana.railway.service;

import com.shahana.railway.enums.CoachType;
import com.shahana.railway.enums.TrainType;
import com.shahana.railway.exception.DuplicateTrainException;
import com.shahana.railway.exception.TrainNotFoundException;
import com.shahana.railway.model.Coach;
import com.shahana.railway.model.Station;
import com.shahana.railway.model.Train;
import com.shahana.railway.repository.CoachRepository;
import com.shahana.railway.repository.SeatRepository;
import com.shahana.railway.repository.StationRepository;
import com.shahana.railway.repository.TrainRepository;
import com.shahana.railway.util.IdGenerator;
import com.shahana.railway.util.RailwayConstants;
import com.shahana.railway.util.ValidationUtil;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public class TrainService {

    private final TrainRepository trainRepository;
    private final StationRepository stationRepository;
    private final CoachRepository coachRepository;
    private final SeatRepository seatRepository;
    private final SeatService seatService;

    public TrainService(
            TrainRepository trainRepository,
            StationRepository stationRepository,
            CoachRepository coachRepository,
            SeatRepository seatRepository,
            SeatService seatService) {
        this.trainRepository = trainRepository;
        this.stationRepository = stationRepository;
        this.coachRepository = coachRepository;
        this.seatRepository = seatRepository;
        this.seatService = seatService;
    }

    public Station addStation(String stationCode, String stationName, String city, String state) {
        if (!ValidationUtil.isValidStationCode(stationCode)) {
            throw new IllegalArgumentException("Station code must be 2 to 5 letters.");
        }
        if (!ValidationUtil.isNotBlank(stationName)) {
            throw new IllegalArgumentException("Station name cannot be empty.");
        }
        String normalizedCode = stationCode.trim().toUpperCase();
        Optional<Station> existing = stationRepository.findByCode(normalizedCode);
        if (existing.isPresent()) {
            return existing.get();
        }
        Station station = new Station(
                IdGenerator.nextStationId(),
                normalizedCode,
                stationName.trim(),
                ValidationUtil.normalizeText(city),
                ValidationUtil.normalizeText(state));
        return stationRepository.save(station);
    }

    public Optional<Station> getStationByCode(String stationCode) {
        return stationRepository.findByCode(stationCode);
    }

    public List<Station> getAllStations() {
        return stationRepository.findAll();
    }

    public Train addTrain(Train train) throws DuplicateTrainException {
        if (train == null) {
            throw new IllegalArgumentException("Train cannot be null.");
        }
        if (!ValidationUtil.isValidTrainNumber(train.getTrainNumber())) {
            throw new IllegalArgumentException(
                    "Train number must be exactly " + RailwayConstants.TRAIN_NUMBER_LENGTH + " digits.");
        }
        if (!ValidationUtil.isNotBlank(train.getTrainName())) {
            throw new IllegalArgumentException("Train name cannot be empty.");
        }
        if (train.getSource() == null || train.getDestination() == null) {
            throw new IllegalArgumentException("Source and destination stations are required.");
        }
        if (train.getSource().equals(train.getDestination())) {
            throw new IllegalArgumentException("Source and destination stations must be different.");
        }
        if (!ValidationUtil.isValidFare(train.getFare())) {
            throw new IllegalArgumentException("Base fare must be greater than 0.");
        }
        if (trainRepository.existsByNumber(train.getTrainNumber())) {
            throw new DuplicateTrainException("Train number already exists: " + train.getTrainNumber());
        }
        if (train.getTrainId() == null || train.getTrainId().trim().isEmpty()) {
            train.setTrainId(IdGenerator.nextTrainId());
        }
        return trainRepository.save(train);
    }

    public Coach addCoachToTrain(String trainNumber, String coachName, CoachType coachType, int totalSeats)
            throws TrainNotFoundException {
        Train train = getTrainByNumber(trainNumber);
        if (!ValidationUtil.isNotBlank(coachName)) {
            throw new IllegalArgumentException("Coach name cannot be empty.");
        }
        if (coachType == null) {
            throw new IllegalArgumentException("Coach type is required.");
        }
        if (!ValidationUtil.isValidPositiveInt(totalSeats)) {
            throw new IllegalArgumentException("Coach seat count must be greater than 0.");
        }
        if (coachRepository.findByTrainNumberAndName(trainNumber, coachName).isPresent()) {
            throw new IllegalArgumentException(
                    "Coach " + coachName + " already exists on train " + trainNumber + ".");
        }

        Coach coach = new Coach(
                IdGenerator.nextCoachId(),
                coachName.trim().toUpperCase(),
                coachType,
                train.getTrainNumber(),
                totalSeats);
        train.addCoach(coach);
        coachRepository.save(coach);
        seatService.generateSeatsForCoach(coach);

        train.recalculateSeatCounts();
        trainRepository.update(train);
        return coach;
    }

    public Train updateTrain(
            String trainNumber,
            String newName,
            TrainType newType,
            LocalTime newDeparture,
            LocalTime newArrival,
            double newFare) throws TrainNotFoundException {
        Train train = getTrainByNumber(trainNumber);
        if (ValidationUtil.isNotBlank(newName)) {
            train.setTrainName(newName.trim());
        }
        if (newType != null) {
            train.setTrainType(newType);
        }
        if (newDeparture != null) {
            train.setDepartureTime(newDeparture);
        }
        if (newArrival != null) {
            train.setArrivalTime(newArrival);
        }
        if (ValidationUtil.isValidFare(newFare)) {
            train.setFare(newFare);
        }
        return trainRepository.update(train);
    }

    public void deleteTrain(String trainNumber) throws TrainNotFoundException {
        getTrainByNumber(trainNumber);
        List<Coach> coaches = coachRepository.findByTrainNumber(trainNumber);
        for (Coach coach : coaches) {
            seatRepository.deleteByCoachId(coach.getCoachId());
        }
        coachRepository.deleteByTrainNumber(trainNumber);
        trainRepository.deleteByNumber(trainNumber);
    }

    public Train getTrainByNumber(String trainNumber) throws TrainNotFoundException {
        return trainRepository.findByNumber(trainNumber)
                .orElseThrow(() -> new TrainNotFoundException("Train not found: " + trainNumber));
    }

    public List<Train> getAllTrains() {
        return trainRepository.findAll();
    }

    public List<Train> searchTrains(String sourceQuery, String destinationQuery) {
        return trainRepository.findBySourceAndDestination(sourceQuery, destinationQuery);
    }

    public List<Train> searchBySource(String sourceQuery) {
        return trainRepository.findBySource(sourceQuery);
    }

    public List<Train> searchByDestination(String destinationQuery) {
        return trainRepository.findByDestination(destinationQuery);
    }

    public List<Train> searchByType(TrainType trainType) {
        return trainRepository.findByType(trainType);
    }

    public List<Coach> getCoachesForTrain(String trainNumber) throws TrainNotFoundException {
        getTrainByNumber(trainNumber);
        return coachRepository.findByTrainNumber(trainNumber);
    }

    public void syncTrainSeatCounts(String trainNumber) {
        trainRepository.findByNumber(trainNumber).ifPresent(train -> {
            train.recalculateSeatCounts();
            trainRepository.update(train);
        });
    }

    public int getTotalTrains() {
        return trainRepository.count();
    }
}
