package com.shahana.railway.repository;

import com.shahana.railway.model.Station;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class StationRepository {

    private final List<Station> stations = new ArrayList<>();
    private final Map<String, Station> stationsById = new HashMap<>();
    private final Map<String, Station> stationsByCode = new HashMap<>();

    public Station save(Station station) {
        if (station == null || station.getStationId() == null || station.getStationCode() == null) {
            throw new IllegalArgumentException("Station, stationId, and stationCode cannot be null.");
        }
        String codeKey = normalizeCode(station.getStationCode());
        Station existing = stationsByCode.get(codeKey);
        if (existing != null) {
            stationsById.remove(existing.getStationId());
            int index = stations.indexOf(existing);
            if (index >= 0) {
                stations.set(index, station);
            } else {
                stations.add(station);
            }
        } else {
            stations.add(station);
        }
        stationsById.put(station.getStationId(), station);
        stationsByCode.put(codeKey, station);
        return station;
    }

    public Optional<Station> findById(String stationId) {
        if (stationId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(stationsById.get(stationId.trim()));
    }

    public Optional<Station> findByCode(String stationCode) {
        if (stationCode == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(stationsByCode.get(normalizeCode(stationCode)));
    }

    public List<Station> findByCity(String city) {
        List<Station> results = new ArrayList<>();
        if (city == null || city.trim().isEmpty()) {
            return results;
        }
        String target = city.trim().toLowerCase();
        for (Station station : stations) {
            if (station.getCity() != null && station.getCity().trim().toLowerCase().equals(target)) {
                results.add(station);
            }
        }
        return results;
    }

    public List<Station> findByNameContaining(String keyword) {
        List<Station> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }
        String target = keyword.trim().toLowerCase();
        for (Station station : stations) {
            if (station.getStationName() != null
                    && station.getStationName().toLowerCase().contains(target)) {
                results.add(station);
            }
        }
        return results;
    }

    public List<Station> findAll() {
        return new ArrayList<>(stations);
    }

    public boolean existsByCode(String stationCode) {
        return stationCode != null && stationsByCode.containsKey(normalizeCode(stationCode));
    }

    public boolean deleteByCode(String stationCode) {
        if (stationCode == null) {
            return false;
        }
        Station removed = stationsByCode.remove(normalizeCode(stationCode));
        if (removed == null) {
            return false;
        }
        stationsById.remove(removed.getStationId());
        stations.remove(removed);
        return true;
    }

    public int count() {
        return stations.size();
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase();
    }
}
