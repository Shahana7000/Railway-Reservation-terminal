package com.shahana.railway.service;

import com.shahana.railway.enums.BookingStatus;
import com.shahana.railway.exception.TicketNotFoundException;
import com.shahana.railway.model.Payment;
import com.shahana.railway.model.Ticket;
import com.shahana.railway.repository.TicketRepository;
import com.shahana.railway.util.DateUtil;
import com.shahana.railway.util.TicketPrinter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public Ticket saveTicket(Ticket ticket) {
        return ticketRepository.save(ticket);
    }

    public Ticket updateTicket(Ticket ticket) {
        return ticketRepository.update(ticket);
    }

    public Ticket getTicketById(String ticketId) throws TicketNotFoundException {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found: " + ticketId));
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public List<Ticket> getTodaysBookings() {
        return ticketRepository.findBookedToday();
    }

    public List<Ticket> getConfirmedTickets() {
        return ticketRepository.findByStatus(BookingStatus.CONFIRMED);
    }

    public List<Ticket> getRacTickets() {
        return ticketRepository.findByStatus(BookingStatus.RAC);
    }

    public List<Ticket> getWaitingListTickets() {
        return ticketRepository.findByStatus(BookingStatus.WAITING_LIST);
    }

    public List<Ticket> getCancelledTickets() {
        return ticketRepository.findByStatus(BookingStatus.CANCELLED);
    }

    public List<Ticket> getPassengerBookingHistory(String passengerId) {
        return ticketRepository.findByPassengerId(passengerId);
    }

    public List<Ticket> getCurrentBookingsForPassenger(String passengerId) {
        LocalDate today = DateUtil.today();
        List<Ticket> current = new ArrayList<>();
        for (Ticket ticket : ticketRepository.findByPassengerId(passengerId)) {
            if (!ticket.isCancelled()
                    && ticket.getJourneyDate() != null
                    && !ticket.getJourneyDate().isBefore(today)) {
                current.add(ticket);
            }
        }
        return current;
    }

    public List<Ticket> getPreviousBookingsForPassenger(String passengerId) {
        LocalDate today = DateUtil.today();
        List<Ticket> previous = new ArrayList<>();
        for (Ticket ticket : ticketRepository.findByPassengerId(passengerId)) {
            if (!ticket.isCancelled()
                    && ticket.getJourneyDate() != null
                    && ticket.getJourneyDate().isBefore(today)) {
                previous.add(ticket);
            }
        }
        return previous;
    }

    public List<Ticket> getCancelledBookingsForPassenger(String passengerId) {
        return ticketRepository.findByPassengerIdAndStatus(passengerId, BookingStatus.CANCELLED);
    }

    public Ticket cancelTicketRecord(Ticket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null.");
        }
        ticket.setBookingStatus(BookingStatus.CANCELLED);
        return ticketRepository.update(ticket);
    }

    public void printTicket(String ticketId, Payment payment) throws TicketNotFoundException {
        Ticket ticket = getTicketById(ticketId);
        TicketPrinter.printTicket(ticket, payment);
    }
}
