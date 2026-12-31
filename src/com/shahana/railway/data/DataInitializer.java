package com.shahana.railway.data;

import com.shahana.railway.enums.CoachType;
import com.shahana.railway.enums.Gender;
import com.shahana.railway.enums.TrainType;
import com.shahana.railway.exception.AuthenticationException;
import com.shahana.railway.exception.DuplicatePassengerException;
import com.shahana.railway.exception.DuplicateTrainException;
import com.shahana.railway.exception.TrainNotFoundException;
import com.shahana.railway.model.Admin;
import com.shahana.railway.model.Route;
import com.shahana.railway.model.Station;
import com.shahana.railway.model.Train;
import com.shahana.railway.service.AuthenticationService;
import com.shahana.railway.service.TrainService;
import com.shahana.railway.util.IdGenerator;

import java.time.LocalTime;

public class DataInitializer {

    private final AuthenticationService authenticationService;
    private final TrainService trainService;

    public DataInitializer(AuthenticationService authenticationService, TrainService trainService) {
        this.authenticationService = authenticationService;
        this.trainService = trainService;
    }

    public void initialize() {
        seedAdmin();
        seedDemoPassenger();
        seedStationsAndTrains();
    }

    private void seedAdmin() {
        try {
            Admin defaultAdmin = new Admin(
                    IdGenerator.nextAdminId(),
                    "System Admin",
                    "admin@railway.com",
                    "admin123");
            authenticationService.registerAdmin(defaultAdmin);
        } catch (AuthenticationException ex) {
            System.out.println("Warning: could not seed default admin - " + ex.getMessage());
        }
    }

    private void seedDemoPassenger() {
        try {
            authenticationService.registerPassenger(
                    "Shahana Parveen",
                    24,
                    Gender.FEMALE,
                    "9876543210",
                    "shahana@example.com",
                    "pass123");
        } catch (DuplicatePassengerException | AuthenticationException ex) {
            System.out.println("Warning: could not seed demo passenger - " + ex.getMessage());
        }
    }

    private void seedStationsAndTrains() {
        Station ndls = trainService.addStation("NDLS", "New Delhi", "New Delhi", "Delhi");
        Station mmct = trainService.addStation("MMCT", "Mumbai Central", "Mumbai", "Maharashtra");
        Station cnb = trainService.addStation("CNB", "Kanpur Central", "Kanpur", "Uttar Pradesh");
        Station hwh = trainService.addStation("HWH", "Howrah Junction", "Kolkata", "West Bengal");
        Station mas = trainService.addStation("MAS", "MGR Chennai Central", "Chennai", "Tamil Nadu");
        Station sbc = trainService.addStation("SBC", "KSR Bengaluru", "Bengaluru", "Karnataka");

        Route mumbaiRoute = new Route("RT-12952", ndls, mmct, 1384);
        seedTrain(
                "12952",
                "Mumbai Rajdhani",
                TrainType.RAJDHANI,
                mumbaiRoute,
                LocalTime.of(16, 55),
                LocalTime.of(8, 35),
                850.0,
                new CoachSpec("A1", CoachType.AC_1_TIER, 4),
                new CoachSpec("B1", CoachType.AC_2_TIER, 8),
                new CoachSpec("B2", CoachType.AC_3_TIER, 8));

        Route howrahRoute = new Route("RT-12302", ndls, hwh, 1451);
        howrahRoute.addStop(cnb);
        seedTrain(
                "12302",
                "Howrah Rajdhani",
                TrainType.RAJDHANI,
                howrahRoute,
                LocalTime.of(16, 50),
                LocalTime.of(9, 55),
                900.0,
                new CoachSpec("A1", CoachType.AC_2_TIER, 8),
                new CoachSpec("B1", CoachType.AC_3_TIER, 8),
                new CoachSpec("S1", CoachType.SLEEPER, 12));

        Route chennaiRoute = new Route("RT-12622", ndls, mas, 2182);
        seedTrain(
                "12622",
                "Tamil Nadu Express",
                TrainType.SUPERFAST,
                chennaiRoute,
                LocalTime.of(21, 5),
                LocalTime.of(6, 15),
                720.0,
                new CoachSpec("S1", CoachType.SLEEPER, 12),
                new CoachSpec("S2", CoachType.SLEEPER, 8),
                new CoachSpec("B1", CoachType.AC_3_TIER, 8));

        Route bengaluruRoute = new Route("RT-20607", mas, sbc, 359);
        seedTrain(
                "20607",
                "Vande Bharat Express",
                TrainType.VANDE_BHARAT,
                bengaluruRoute,
                LocalTime.of(5, 50),
                LocalTime.of(10, 20),
                480.0,
                new CoachSpec("C1", CoachType.CHAIR_CAR, 10),
                new CoachSpec("C2", CoachType.CHAIR_CAR, 10));
    }

    private void seedTrain(
            String trainNumber,
            String trainName,
            TrainType trainType,
            Route route,
            LocalTime departureTime,
            LocalTime arrivalTime,
            double baseFare,
            CoachSpec... coachSpecs) {
        Train train = new Train(
                IdGenerator.nextTrainId(),
                trainNumber,
                trainName,
                trainType,
                route,
                departureTime,
                arrivalTime,
                0,
                baseFare);
        try {
            trainService.addTrain(train);
            for (CoachSpec spec : coachSpecs) {
                trainService.addCoachToTrain(trainNumber, spec.name, spec.type, spec.totalSeats);
            }
        } catch (DuplicateTrainException | TrainNotFoundException ex) {
            System.out.println("Warning: could not seed train " + trainNumber + " - " + ex.getMessage());
        }
    }

    private static final class CoachSpec {
        private final String name;
        private final CoachType type;
        private final int totalSeats;

        private CoachSpec(String name, CoachType type, int totalSeats) {
            this.name = name;
            this.type = type;
            this.totalSeats = totalSeats;
        }
    }
}
