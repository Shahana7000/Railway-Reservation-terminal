package com.shahana.railway.service;

import com.shahana.railway.enums.BookingStatus;
import com.shahana.railway.enums.CoachType;
import com.shahana.railway.exception.SeatNotAvailableException;
import com.shahana.railway.model.Seat;
import com.shahana.railway.model.Ticket;
import com.shahana.railway.repository.TicketRepository;
import com.shahana.railway.util.RailwayConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;

public class WaitingListService {

    private final TicketRepository ticketRepository;
    private final SeatService seatService;

    private final Queue<Ticket> racQueue = new LinkedList<>();
    private final Queue<Ticket> waitingListQueue = new LinkedList<>();
    private final Map<String, CoachType> requestedCoachTypes = new HashMap<>();

    public WaitingListService(TicketRepository ticketRepository, SeatService seatService) {
        this.ticketRepository = ticketRepository;
        this.seatService = seatService;
    }

    public boolean canAddToRac() {
        return racQueue.size() < RailwayConstants.MAX_RAC_COUNT;
    }

    public boolean canAddToWaitingList() {
        return waitingListQueue.size() < RailwayConstants.MAX_WAITING_LIST_COUNT;
    }

    public void addToRac(Ticket ticket) {
        addToRac(ticket, null);
    }

    public void addToRac(Ticket ticket, CoachType requestedCoachType) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null.");
        }
        ticket.setBookingStatus(BookingStatus.RAC);
        racQueue.offer(ticket);
        if (requestedCoachType != null) {
            requestedCoachTypes.put(ticket.getTicketId(), requestedCoachType);
        }
        ticketRepository.save(ticket);
    }

    public void addToWaitingList(Ticket ticket) {
        addToWaitingList(ticket, null);
    }

    public void addToWaitingList(Ticket ticket, CoachType requestedCoachType) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null.");
        }
        ticket.setBookingStatus(BookingStatus.WAITING_LIST);
        waitingListQueue.offer(ticket);
        if (requestedCoachType != null) {
            requestedCoachTypes.put(ticket.getTicketId(), requestedCoachType);
        }
        ticketRepository.save(ticket);
    }

    public Optional<Ticket> promoteNextPassenger(String trainNumber, Seat freedSeat) {
        if (trainNumber == null || freedSeat == null) {
            return Optional.empty();
        }
        CoachType freedCoachType = freedSeat.getCoach() != null ? freedSeat.getCoach().getCoachType() : null;

        // Promote from RAC first, then promote the next Waiting List ticket into RAC
        Ticket racCandidate = pollMatching(racQueue, trainNumber, freedCoachType);
        if (racCandidate != null) {
            if (confirmWithSeat(racCandidate, freedSeat)) {
                if (canAddToRac()) {
                    Ticket wlCandidate = pollMatching(waitingListQueue, trainNumber, freedCoachType);
                    if (wlCandidate != null) {
                        wlCandidate.setBookingStatus(BookingStatus.RAC);
                        racQueue.offer(wlCandidate);
                        ticketRepository.update(wlCandidate);
                    }
                }
                return Optional.of(racCandidate);
            }
            racQueue.offer(racCandidate);
            return Optional.empty();
        }

        // Otherwise promote directly from Waiting List
        Ticket wlCandidate = pollMatching(waitingListQueue, trainNumber, freedCoachType);
        if (wlCandidate != null) {
            if (confirmWithSeat(wlCandidate, freedSeat)) {
                return Optional.of(wlCandidate);
            }
            waitingListQueue.offer(wlCandidate);
        }
        return Optional.empty();
    }

    public boolean removeFromQueues(String ticketId) {
        if (ticketId == null) {
            return false;
        }
        String key = ticketId.trim();
        boolean removed = removeById(racQueue, key) || removeById(waitingListQueue, key);
        if (removed) {
            requestedCoachTypes.remove(key);
        }
        return removed;
    }

    public List<Ticket> getRacList() {
        return new ArrayList<>(racQueue);
    }

    public List<Ticket> getWaitingList() {
        return new ArrayList<>(waitingListQueue);
    }

    public int getRacCount() {
        return racQueue.size();
    }

    public int getWaitingListCount() {
        return waitingListQueue.size();
    }

    public int getWaitingListPosition(String ticketId) {
        return findPosition(waitingListQueue, ticketId);
    }

    public int getRacPosition(String ticketId) {
        return findPosition(racQueue, ticketId);
    }

    private Ticket pollMatching(Queue<Ticket> queue, String trainNumber, CoachType coachType) {
        Iterator<Ticket> iterator = queue.iterator();
        while (iterator.hasNext()) {
            Ticket ticket = iterator.next();
            boolean sameTrain = ticket.getTrain() != null
                    && trainNumber.equals(ticket.getTrain().getTrainNumber());
            CoachType requested = requestedCoachTypes.get(ticket.getTicketId());
            boolean compatibleCoach = requested == null || coachType == null || requested == coachType;
            if (sameTrain && compatibleCoach) {
                iterator.remove();
                return ticket;
            }
        }
        return null;
    }

    private boolean confirmWithSeat(Ticket ticket, Seat seat) {
        try {
            Seat allocated = seatService.allocateSpecificSeat(seat);
            ticket.setSeat(allocated);
            ticket.setCoach(allocated.getCoach());
            ticket.setBookingStatus(BookingStatus.CONFIRMED);
            requestedCoachTypes.remove(ticket.getTicketId());
            ticketRepository.update(ticket);
            return true;
        } catch (SeatNotAvailableException ex) {
            return false;
        }
    }

    private boolean removeById(Queue<Ticket> queue, String ticketId) {
        Iterator<Ticket> iterator = queue.iterator();
        while (iterator.hasNext()) {
            Ticket ticket = iterator.next();
            if (ticketId.equals(ticket.getTicketId())) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    private int findPosition(Queue<Ticket> queue, String ticketId) {
        if (ticketId == null) {
            return -1;
        }
        String key = ticketId.trim();
        int position = 1;
        for (Ticket ticket : queue) {
            if (key.equals(ticket.getTicketId())) {
                return position;
            }
            position++;
        }
        return -1;
    }
}
