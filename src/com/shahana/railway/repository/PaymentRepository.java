package com.shahana.railway.repository;

import com.shahana.railway.enums.PaymentStatus;
import com.shahana.railway.model.Payment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PaymentRepository {

    private final List<Payment> payments = new ArrayList<>();
    private final Map<String, Payment> paymentsById = new HashMap<>();
    private final Map<String, Payment> paymentsByTicketId = new HashMap<>();

    public Payment save(Payment payment) {
        if (payment == null || payment.getPaymentId() == null) {
            throw new IllegalArgumentException("Payment and paymentId cannot be null.");
        }
        if (paymentsById.containsKey(payment.getPaymentId())) {
            return update(payment);
        }
        payments.add(payment);
        indexPayment(payment);
        return payment;
    }

    public Payment update(Payment payment) {
        if (payment == null || payment.getPaymentId() == null) {
            throw new IllegalArgumentException("Payment and paymentId cannot be null.");
        }
        Payment existing = paymentsById.get(payment.getPaymentId());
        if (existing == null) {
            return save(payment);
        }
        if (existing.getTicketId() != null) {
            paymentsByTicketId.remove(existing.getTicketId().trim());
        }
        int index = payments.indexOf(existing);
        if (index >= 0) {
            payments.set(index, payment);
        } else {
            payments.add(payment);
        }
        indexPayment(payment);
        return payment;
    }

    public Optional<Payment> findById(String paymentId) {
        if (paymentId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(paymentsById.get(paymentId.trim()));
    }

    public Optional<Payment> findByTicketId(String ticketId) {
        if (ticketId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(paymentsByTicketId.get(ticketId.trim()));
    }

    public List<Payment> findByPassengerId(String passengerId) {
        List<Payment> results = new ArrayList<>();
        if (passengerId == null) {
            return results;
        }
        String key = passengerId.trim();
        for (Payment payment : payments) {
            if (key.equals(payment.getPassengerId())) {
                results.add(payment);
            }
        }
        return results;
    }

    public List<Payment> findByStatus(PaymentStatus status) {
        List<Payment> results = new ArrayList<>();
        if (status == null) {
            return results;
        }
        for (Payment payment : payments) {
            if (payment.getPaymentStatus() == status) {
                results.add(payment);
            }
        }
        return results;
    }

    public List<Payment> findAll() {
        return new ArrayList<>(payments);
    }

    public boolean deleteById(String paymentId) {
        if (paymentId == null) {
            return false;
        }
        Payment removed = paymentsById.remove(paymentId.trim());
        if (removed == null) {
            return false;
        }
        if (removed.getTicketId() != null) {
            paymentsByTicketId.remove(removed.getTicketId().trim());
        }
        payments.remove(removed);
        return true;
    }

    public int count() {
        return payments.size();
    }

    private void indexPayment(Payment payment) {
        paymentsById.put(payment.getPaymentId(), payment);
        if (payment.getTicketId() != null && !payment.getTicketId().trim().isEmpty()) {
            paymentsByTicketId.put(payment.getTicketId().trim(), payment);
        }
    }
}
