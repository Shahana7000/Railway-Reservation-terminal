package com.shahana.railway.repository;

import com.shahana.railway.enums.CoachType;
import com.shahana.railway.model.Coach;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CoachRepository {

    private final List<Coach> coaches = new ArrayList<>();
    private final Map<String, Coach> coachesById = new HashMap<>();

    public Coach save(Coach coach) {
        if (coach == null || coach.getCoachId() == null) {
            throw new IllegalArgumentException("Coach and coachId cannot be null.");
        }
        if (coachesById.containsKey(coach.getCoachId())) {
            return update(coach);
        }
        coaches.add(coach);
        coachesById.put(coach.getCoachId(), coach);
        return coach;
    }

    public Coach update(Coach coach) {
        if (coach == null || coach.getCoachId() == null) {
            throw new IllegalArgumentException("Coach and coachId cannot be null.");
        }
        Coach existing = coachesById.get(coach.getCoachId());
        if (existing == null) {
            return save(coach);
        }
        int index = coaches.indexOf(existing);
        if (index >= 0) {
            coaches.set(index, coach);
        } else {
            coaches.add(coach);
        }
        coachesById.put(coach.getCoachId(), coach);
        return coach;
    }

    public Optional<Coach> findById(String coachId) {
        if (coachId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(coachesById.get(coachId.trim()));
    }

    public List<Coach> findByTrainNumber(String trainNumber) {
        List<Coach> results = new ArrayList<>();
        if (trainNumber == null) {
            return results;
        }
        String key = trainNumber.trim();
        for (Coach coach : coaches) {
            if (key.equals(coach.getTrainNumber())) {
                results.add(coach);
            }
        }
        return results;
    }

    public List<Coach> findByTrainNumberAndType(String trainNumber, CoachType coachType) {
        List<Coach> results = new ArrayList<>();
        if (trainNumber == null || coachType == null) {
            return results;
        }
        String key = trainNumber.trim();
        for (Coach coach : coaches) {
            if (key.equals(coach.getTrainNumber()) && coach.getCoachType() == coachType) {
                results.add(coach);
            }
        }
        return results;
    }

    public Optional<Coach> findByTrainNumberAndName(String trainNumber, String coachName) {
        if (trainNumber == null || coachName == null) {
            return Optional.empty();
        }
        String trainKey = trainNumber.trim();
        String nameKey = coachName.trim().toLowerCase();
        for (Coach coach : coaches) {
            if (trainKey.equals(coach.getTrainNumber())
                    && coach.getCoachName() != null
                    && coach.getCoachName().trim().toLowerCase().equals(nameKey)) {
                return Optional.of(coach);
            }
        }
        return Optional.empty();
    }

    public List<Coach> findAll() {
        return new ArrayList<>(coaches);
    }

    public boolean deleteById(String coachId) {
        if (coachId == null) {
            return false;
        }
        Coach removed = coachesById.remove(coachId.trim());
        if (removed == null) {
            return false;
        }
        coaches.remove(removed);
        return true;
    }

    public int deleteByTrainNumber(String trainNumber) {
        if (trainNumber == null) {
            return 0;
        }
        String key = trainNumber.trim();
        int removedCount = 0;
        Iterator<Coach> iterator = coaches.iterator();
        while (iterator.hasNext()) {
            Coach coach = iterator.next();
            if (key.equals(coach.getTrainNumber())) {
                iterator.remove();
                coachesById.remove(coach.getCoachId());
                removedCount++;
            }
        }
        return removedCount;
    }

    public int count() {
        return coaches.size();
    }
}
