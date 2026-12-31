package com.shahana.railway.config;

import com.shahana.railway.data.DataInitializer;
import com.shahana.railway.data.DataLoader;
import com.shahana.railway.menu.AdminMenu;
import com.shahana.railway.menu.BookingMenu;
import com.shahana.railway.menu.MainMenu;
import com.shahana.railway.menu.PassengerMenu;
import com.shahana.railway.menu.ReportMenu;
import com.shahana.railway.repository.CoachRepository;
import com.shahana.railway.repository.PassengerRepository;
import com.shahana.railway.repository.PaymentRepository;
import com.shahana.railway.repository.SeatRepository;
import com.shahana.railway.repository.StationRepository;
import com.shahana.railway.repository.TicketRepository;
import com.shahana.railway.repository.TrainRepository;
import com.shahana.railway.service.AuthenticationService;
import com.shahana.railway.service.BookingService;
import com.shahana.railway.service.PassengerService;
import com.shahana.railway.service.PaymentService;
import com.shahana.railway.service.ReportService;
import com.shahana.railway.service.SeatService;
import com.shahana.railway.service.TicketService;
import com.shahana.railway.service.TrainService;
import com.shahana.railway.service.WaitingListService;

public class ApplicationConfig {

    // Repositories
    private final PassengerRepository passengerRepository;
    private final StationRepository stationRepository;
    private final TrainRepository trainRepository;
    private final CoachRepository coachRepository;
    private final SeatRepository seatRepository;
    private final TicketRepository ticketRepository;
    private final PaymentRepository paymentRepository;

    // Services
    private final AuthenticationService authenticationService;
    private final PassengerService passengerService;
    private final SeatService seatService;
    private final TrainService trainService;
    private final PaymentService paymentService;
    private final TicketService ticketService;
    private final WaitingListService waitingListService;
    private final BookingService bookingService;
    private final ReportService reportService;

    // Menus
    private final ReportMenu reportMenu;
    private final BookingMenu bookingMenu;
    private final PassengerMenu passengerMenu;
    private final AdminMenu adminMenu;
    private final MainMenu mainMenu;

    // Data Layer
    private final DataLoader dataLoader;
    private final DataInitializer dataInitializer;

    public ApplicationConfig() {
        // 1. Initialize repositories
        this.passengerRepository = new PassengerRepository();
        this.stationRepository = new StationRepository();
        this.trainRepository = new TrainRepository();
        this.coachRepository = new CoachRepository();
        this.seatRepository = new SeatRepository();
        this.ticketRepository = new TicketRepository();
        this.paymentRepository = new PaymentRepository();

        // 2. Initialize services
        this.authenticationService = new AuthenticationService(passengerRepository);
        this.passengerService = new PassengerService(passengerRepository);
        this.seatService = new SeatService(seatRepository, coachRepository);
        this.trainService = new TrainService(
                trainRepository, stationRepository, coachRepository, seatRepository, seatService);
        this.paymentService = new PaymentService(paymentRepository);
        this.ticketService = new TicketService(ticketRepository);
        this.waitingListService = new WaitingListService(ticketRepository, seatService);
        this.bookingService = new BookingService(
                trainService,
                passengerService,
                seatService,
                paymentService,
                ticketService,
                waitingListService);
        this.reportService = new ReportService(
                trainRepository,
                passengerRepository,
                ticketRepository,
                seatRepository,
                paymentRepository,
                waitingListService);

        // 3. Initialize menus
        this.reportMenu = new ReportMenu(reportService);
        this.bookingMenu = new BookingMenu(
                bookingService,
                trainService,
                seatService,
                paymentService,
                ticketService,
                waitingListService);
        this.passengerMenu = new PassengerMenu(
                authenticationService,
                passengerService,
                trainService,
                ticketService,
                paymentService,
                bookingMenu);
        this.adminMenu = new AdminMenu(
                authenticationService,
                trainService,
                passengerService,
                ticketService,
                waitingListService,
                bookingService,
                reportMenu);
        this.mainMenu = new MainMenu(authenticationService, adminMenu, passengerMenu);

        // 4. Initialize data utilities
        this.dataLoader = new DataLoader(
                passengerRepository,
                stationRepository,
                trainRepository,
                coachRepository,
                seatRepository,
                ticketRepository,
                paymentRepository);
        this.dataInitializer = new DataInitializer(authenticationService, trainService);
    }

    public MainMenu getMainMenu() {
        return mainMenu;
    }

    public DataLoader getDataLoader() {
        return dataLoader;
    }

    public DataInitializer getDataInitializer() {
        return dataInitializer;
    }

    public AuthenticationService getAuthenticationService() {
        return authenticationService;
    }

    public TrainService getTrainService() {
        return trainService;
    }

    public BookingService getBookingService() {
        return bookingService;
    }

    public ReportService getReportService() {
        return reportService;
    }
}
