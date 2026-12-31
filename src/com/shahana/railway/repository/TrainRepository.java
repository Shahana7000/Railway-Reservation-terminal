package com.shahana.railway.repository;

import com.shahana.railway.enums.TrainType;
import com.shahana.railway.model.Route;
import com.shahana.railway.model.Station;
import com.shahana.railway.model.Train;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class TrainRepository {

    private final List<Train> trains = new ArrayList<>();
    private final Map<String, Train> trainsByNumber = new HashMap<>();
    private final Set<String> trainNumbers = new HashSet<>();

    public Train save(Train train) {
        if (train == null || train.getTrainNumber() == null) {
            throw new IllegalArgumentException("Train and trainNumber cannot be null.");
        }
        String key = train.getTrainNumber().trim();
        if (trainsByNumber.containsKey(key)) {
            return update(train);
        }
        trains.add(train);
        trainsByNumber.put(key, train);
        trainNumbers.add(key);
        return train;
    }

    public Train update(Train train) {
        if (train == null || train.getTrainNumber() == null) {
            throw new IllegalArgumentException("Train and trainNumber cannot be null.");
        }
        String key = train.getTrainNumber().trim();
        Train existing = trainsByNumber.get(key);
        if (existing == null) {
            return save(train);
        }
        int index = trains.indexOf(existing);
        if (index >= 0) {
            trains.set(index, train);
        } else {
            trains.add(train);
        }
        trainsByNumber.put(key, train);
        trainNumbers.add(key);
        return train;
    }

    public Optional<Train> findByNumber(String trainNumber) {
        if (trainNumber == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(trainsByNumber.get(trainNumber.trim()));
    }

    public List<Train> findAll() {
        return new ArrayList<>(trains);
    }

    public List<Train> findBySourceAndDestination(String sourceQuery, String destinationQuery) {
        List<Train> results = new ArrayList<>();
        if (sourceQuery == null || destinationQuery == null) {
            return results;
        }
        for (Train train : trains) {
            if (matchesRoute(train, sourceQuery, destinationQuery)) {
                results.add(train);
            }
        }
        return results;
    }

    public List<Train> findBySource(String sourceQuery) {
        List<Train> results = new ArrayList<>();
        if (sourceQuery == null) {
            return results;
        }
        for (Train train : trains) {
            if (matchesStation(train.getSource(), sourceQuery)) {
                results.add(train);
            }
        }
        return results;
    }

    public List<Train> findByDestination(String destinationQuery) {
        List<Train> results = new ArrayList<>();
        if (destinationQuery == null) {
            return results;
        }
        for (Train train : trains) {
            if (matchesStation(train.getDestination(), destinationQuery)) {
                results.add(train);
            }
        }
        return results;
    }

    public List<Train> findByType(TrainType trainType) {
        List<Train> results = new ArrayList<>();
        if (trainType == null) {
            return results;
        }
        for (Train train : trains) {
            if (train.getTrainType() == trainType) {
                results.add(train);
            }
        }
        return results;
    }

    public boolean existsByNumber(String trainNumber) {
        return trainNumber != null && trainNumbers.contains(trainNumber.trim());
    }

    public boolean deleteByNumber(String trainNumber) {
        if (trainNumber == null) {
            return false;
        }
        String key = trainNumber.trim();
        Train removed = trainsByNumber.remove(key);
        if (removed == null) {
            return false;
        }
        trainNumbers.remove(key);
        trains.remove(removed);
        return true;
    }

    public int count() {
        return trains.size();
    }

    private boolean matchesRoute(Train train, String sourceQuery, String destinationQuery) {
        Route route = train.getRoute();
        if (route != null && !route.getStops().isEmpty()) {
            List<Station> orderedStations = new ArrayList<>();
            if (route.getSource() != null) {
                orderedStations.add(route.getSource());
            }
            orderedStations.addAll(route.getStops());
            if (route.getDestination() != null && !route.getDestination().equals(route.getSource())) {
                orderedStations.add(route.getDestination());
            }

            int fromIndex = -1;
            int toIndex = -1;
            for (int i = 0; i < orderedStations.size(); i++) {
                Station station = orderedStations.get(i);
                if (fromIndex == -1 && matchesStation(station, sourceQuery)) {
                    fromIndex = i;
                }
                if (matchesStation(station, destinationQuery)) {
                    toIndex = i;
                }
            }
            return fromIndex >= 0 && toIndex > fromIndex;
        }
        return matchesStation(train.getSource(), sourceQuery)
                && matchesStation(train.getDestination(), destinationQuery);
    }

    private boolean matchesStation(Station station, String query) {
        if (station == null || query == null || query.trim().isEmpty()) {
            return false;
        }
        String target = query.trim().toLowerCase();
        return equalsIgnoreCase(station.getStationCode(), target)
                || equalsIgnoreCase(station.getStationName(), target)
                || equalsIgnoreCase(station.getCity(), target);
    }

    private boolean equalsIgnoreCase(String value, String lowerTarget) {
        return value != null && value.trim().toLowerCase().equals(lowerTarget);
    }
}
