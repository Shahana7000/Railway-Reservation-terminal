package com.shahana.railway.service;

import com.shahana.railway.enums.BookingStatus;
import com.shahana.railway.enums.CoachType;
import com.shahana.railway.enums.PaymentMode;
import com.shahana.railway.enums.SeatType;
import com.shahana.railway.exception.InvalidBookingException;
import com.shahana.railway.exception.PassengerNotFoundException;
import com.shahana.railway.exception.SeatNotAvailableException;
import com.shahana.railway.exception.TicketNotFoundException;
import com.shahana.railway.exception.TrainNotFoundException;
import com.shahana.railway.model.Coach;
import com.shahana.railway.model.Passenger;
import com.shahana.railway.model.Seat;
import com.shahana.railway.model.Ticket;
import com.shahana.railway.model.Train;
import com.shahana.railway.util.DateUtil;
import com.shahana.railway.util.FareCalculator;
import com.shahana.railway.util.IdGenerator;
import com.shahana.railway.util.RailwayConstants;

import java.time.LocalDate;
import java.util.List;

public class BookingService {

    private final TrainService trainService;
    private final PassengerService passengerService;
    private final SeatService seatService;
    private final PaymentService paymentService;
    private final TicketService ticketService;
    private final WaitingListService waitingListService;

    public BookingService(
            TrainService trainService,
            PassengerService passengerService,
            SeatService seatService,
            PaymentService paymentService,
            TicketService ticketService,
            WaitingListService waitingListService) {
        this.trainService = trainService;
        this.passengerService = passengerService;
        this.seatService = seatService;
        this.paymentService = paymentService;
        this.ticketService = ticketService;
        this.waitingListService = waitingListService;
    }

    public double estimateFare(String trainNumber, CoachType coachType) throws TrainNotFoundException {
        Train train = trainService.getTrainByNumber(trainNumber);
        return FareCalculator.calculateFare(train, coachType);
    }

    public Ticket bookTicket(
            String passengerId,
            String trainNumber,
            LocalDate journeyDate,
            CoachType coachType,
            SeatType preferredSeatType,
            PaymentMode paymentMode,
            boolean allowWaitlist)
            throws PassengerNotFoundException,
            TrainNotFoundException,
            SeatNotAvailableException,
            InvalidBookingException {

        if (journeyDate == null || !DateUtil.isWithinBookingWindow(journeyDate)) {
            throw new InvalidBookingException(
                    "Journey date must be between today and "
                            + RailwayConstants.MAX_ADVANCE_BOOKING_DAYS + " days ahead.");
        }
        if (coachType == null) {
            throw new InvalidBookingException("Coach type is required.");
        }
        if (paymentMode == null) {
            throw new InvalidBookingException("Payment mode is required.");
        }

        Passenger passenger = passengerService.getPassengerById(passengerId);
        Train train = trainService.getTrainByNumber(trainNumber);

        boolean hasCoachType = false;
        List<Coach> coaches = trainService.getCoachesForTrain(trainNumber);
        for (Coach coach : coaches) {
            if (coach.getCoachType() == coachType) {
                hasCoachType = true;
                break;
            }
        }
        if (!hasCoachType) {
            throw new InvalidBookingException(
                    "Train " + trainNumber + " does not have " + coachType + " coaches.");
        }

        double fare = FareCalculator.calculateFare(train, coachType);
        String ticketId = IdGenerator.nextTicketId();

        Seat allocatedSeat = null;
        BookingStatus status;
        try {
            allocatedSeat = seatService.allocateSeat(trainNumber, coachType, preferredSeatType);
            status = BookingStatus.CONFIRMED;
        } catch (SeatNotAvailableException ex) {
            if (!allowWaitlist) {
                throw ex;
            }
            if (waitingListService.canAddToRac()) {
                status = BookingStatus.RAC;
            } else if (waitingListService.canAddToWaitingList()) {
                status = BookingStatus.WAITING_LIST;
            } else {
                throw new SeatNotAvailableException("No seats, RAC, or waiting list slots available.");
            }
        }

        Ticket ticket = new Ticket(
                ticketId,
                passenger,
                train,
                journeyDate,
                DateUtil.now(),
                allocatedSeat != null ? allocatedSeat.getCoach() : null,
                allocatedSeat,
                fare,
                status);

        try {
            paymentService.processPayment(ticketId, passenger.getPassengerId(), fare, paymentMode);
        } catch (InvalidBookingException ex) {
            if (allocatedSeat != null) {
                seatService.releaseSeat(allocatedSeat);
            }
            throw ex;
        }

        if (status == BookingStatus.RAC) {
            waitingListService.addToRac(ticket, coachType);
        } else if (status == BookingStatus.WAITING_LIST) {
            waitingListService.addToWaitingList(ticket, coachType);
        } else {
            ticketService.saveTicket(ticket);
        }

        trainService.syncTrainSeatCounts(trainNumber);
        return ticket;
    }

    public double cancelTicket(String ticketId) throws TicketNotFoundException, InvalidBookingException {
        return cancelTicket(ticketId, null);
    }

    public double cancelTicket(String ticketId, String requestingPassengerId)
            throws TicketNotFoundException, InvalidBookingException {
        Ticket ticket = ticketService.getTicketById(ticketId);

        if (requestingPassengerId != null
                && (ticket.getPassenger() == null
                || !requestingPassengerId.equals(ticket.getPassenger().getPassengerId()))) {
            throw new InvalidBookingException("You can only cancel your own tickets.");
        }
        if (ticket.isCancelled()) {
            throw new InvalidBookingException("Ticket " + ticketId + " is already cancelled.");
        }
        if (ticket.getJourneyDate() != null && ticket.getJourneyDate().isBefore(DateUtil.today())) {
            throw new InvalidBookingException("Cannot cancel a ticket for a past journey date.");
        }

        Seat freedSeat = ticket.getSeat();
        String trainNumber = ticket.getTrain() != null ? ticket.getTrain().getTrainNumber() : null;

        ticketService.cancelTicketRecord(ticket);

        if (freedSeat != null) {
            seatService.releaseSeat(freedSeat);
            if (trainNumber != null) {
                waitingListService.promoteNextPassenger(trainNumber, freedSeat);
                trainService.syncTrainSeatCounts(trainNumber);
            }
        } else {
            waitingListService.removeFromQueues(ticketId);
        }

        paymentService.refundPayment(ticketId);
        return FareCalculator.calculateRefundAmount(ticket.getFare());
    }
}
