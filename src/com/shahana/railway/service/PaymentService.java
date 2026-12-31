package com.shahana.railway.service;

import com.shahana.railway.enums.PaymentMode;
import com.shahana.railway.enums.PaymentStatus;
import com.shahana.railway.exception.InvalidBookingException;
import com.shahana.railway.model.Payment;
import com.shahana.railway.repository.PaymentRepository;
import com.shahana.railway.util.DateUtil;
import com.shahana.railway.util.IdGenerator;
import com.shahana.railway.util.ValidationUtil;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment processPayment(
            String ticketId,
            String passengerId,
            double amount,
            PaymentMode paymentMode) throws InvalidBookingException {
        if (!ValidationUtil.isNotBlank(ticketId) || !ValidationUtil.isNotBlank(passengerId)) {
            throw new InvalidBookingException("Ticket ID and Passenger ID are required for payment.");
        }
        if (!ValidationUtil.isValidFare(amount)) {
            throw new InvalidBookingException("Payment amount must be greater than 0.");
        }
        if (paymentMode == null) {
            throw new InvalidBookingException("Payment mode is required.");
        }

        String transactionRef = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Payment payment = new Payment(
                IdGenerator.nextPaymentId(),
                ticketId.trim(),
                passengerId.trim(),
                amount,
                paymentMode,
                PaymentStatus.SUCCESS,
                DateUtil.now(),
                transactionRef);
        return paymentRepository.save(payment);
    }

    public Optional<Payment> refundPayment(String ticketId) {
        Optional<Payment> paymentOpt = paymentRepository.findByTicketId(ticketId);
        if (!paymentOpt.isPresent()) {
            return Optional.empty();
        }
        Payment payment = paymentOpt.get();
        if (payment.isSuccessful()) {
            payment.setPaymentStatus(PaymentStatus.REFUNDED);
            payment.setPaymentTime(DateUtil.now());
            paymentRepository.update(payment);
        }
        return Optional.of(payment);
    }

    public Optional<Payment> getPaymentByTicketId(String ticketId) {
        return paymentRepository.findByTicketId(ticketId);
    }

    public List<Payment> getPaymentsByPassengerId(String passengerId) {
        return paymentRepository.findByPassengerId(passengerId);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public double getTotalSuccessfulPaymentsAmount() {
        double total = 0.0;
        for (Payment payment : paymentRepository.findByStatus(PaymentStatus.SUCCESS)) {
            total += payment.getAmount();
        }
        return Math.round(total * 100.0) / 100.0;
    }
}
