package com.shahana.railway.repository;

import com.shahana.railway.enums.BookingStatus;
import com.shahana.railway.model.Ticket;
import com.shahana.railway.util.DateUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class TicketRepository {

    private final List<Ticket> tickets = new ArrayList<>();
    private final Map<String, Ticket> ticketsById = new HashMap<>();
    private final Set<String> ticketIds = new HashSet<>();

    public Ticket save(Ticket ticket) {
        if (ticket == null || ticket.getTicketId() == null) {
            throw new IllegalArgumentException("Ticket and ticketId cannot be null.");
        }
        String key = ticket.getTicketId().trim();
        if (ticketsById.containsKey(key)) {
            return update(ticket);
        }
        tickets.add(ticket);
        ticketsById.put(key, ticket);
        ticketIds.add(key);
        return ticket;
    }

    public Ticket update(Ticket ticket) {
        if (ticket == null || ticket.getTicketId() == null) {
            throw new IllegalArgumentException("Ticket and ticketId cannot be null.");
        }
        String key = ticket.getTicketId().trim();
        Ticket existing = ticketsById.get(key);
        if (existing == null) {
            return save(ticket);
        }
        int index = tickets.indexOf(existing);
        if (index >= 0) {
            tickets.set(index, ticket);
        } else {
            tickets.add(ticket);
        }
        ticketsById.put(key, ticket);
        ticketIds.add(key);
        return ticket;
    }

    public Optional<Ticket> findById(String ticketId) {
        if (ticketId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(ticketsById.get(ticketId.trim()));
    }

    public List<Ticket> findAll() {
        return new ArrayList<>(tickets);
    }

    public List<Ticket> findByPassengerId(String passengerId) {
        List<Ticket> results = new ArrayList<>();
        if (passengerId == null) {
            return results;
        }
        String key = passengerId.trim();
        for (Ticket ticket : tickets) {
            if (ticket.getPassenger() != null && key.equals(ticket.getPassenger().getPassengerId())) {
                results.add(ticket);
            }
        }
        return results;
    }

    public List<Ticket> findByTrainNumber(String trainNumber) {
        List<Ticket> results = new ArrayList<>();
        if (trainNumber == null) {
            return results;
        }
        String key = trainNumber.trim();
        for (Ticket ticket : tickets) {
            if (ticket.getTrain() != null && key.equals(ticket.getTrain().getTrainNumber())) {
                results.add(ticket);
            }
        }
        return results;
    }

    public List<Ticket> findByJourneyDate(LocalDate journeyDate) {
        List<Ticket> results = new ArrayList<>();
        if (journeyDate == null) {
            return results;
        }
        for (Ticket ticket : tickets) {
            if (journeyDate.equals(ticket.getJourneyDate())) {
                results.add(ticket);
            }
        }
        return results;
    }

    public List<Ticket> findBookedToday() {
        List<Ticket> results = new ArrayList<>();
        for (Ticket ticket : tickets) {
            if (DateUtil.isToday(ticket.getBookingTime())) {
                results.add(ticket);
            }
        }
        return results;
    }

    public List<Ticket> findByStatus(BookingStatus status) {
        List<Ticket> results = new ArrayList<>();
        if (status == null) {
            return results;
        }
        for (Ticket ticket : tickets) {
            if (ticket.getBookingStatus() == status) {
                results.add(ticket);
            }
        }
        return results;
    }

    public List<Ticket> findByPassengerIdAndStatus(String passengerId, BookingStatus status) {
        List<Ticket> results = new ArrayList<>();
        if (passengerId == null || status == null) {
            return results;
        }
        String key = passengerId.trim();
        for (Ticket ticket : tickets) {
            if (ticket.getPassenger() != null
                    && key.equals(ticket.getPassenger().getPassengerId())
                    && ticket.getBookingStatus() == status) {
                results.add(ticket);
            }
        }
        return results;
    }

    public boolean existsById(String ticketId) {
        return ticketId != null && ticketIds.contains(ticketId.trim());
    }

    public boolean deleteById(String ticketId) {
        if (ticketId == null) {
            return false;
        }
        String key = ticketId.trim();
        Ticket removed = ticketsById.remove(key);
        if (removed == null) {
            return false;
        }
        ticketIds.remove(key);
        tickets.remove(removed);
        return true;
    }

    public int count() {
        return tickets.size();
    }

    public int countByStatus(BookingStatus status) {
        if (status == null) {
            return 0;
        }
        int total = 0;
        for (Ticket ticket : tickets) {
            if (ticket.getBookingStatus() == status) {
                total++;
            }
        }
        return total;
    }
}
