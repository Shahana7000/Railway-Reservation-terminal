package com.shahana.railway.model;

import com.shahana.railway.enums.PaymentMode;
import com.shahana.railway.enums.PaymentStatus;
import com.shahana.railway.util.DateUtil;
import com.shahana.railway.util.RailwayConstants;

import java.time.LocalDateTime;
import java.util.Objects;

public class Payment {

    private String paymentId;
    private String ticketId;
    private String passengerId;
    private double amount;
    private PaymentMode paymentMode;
    private PaymentStatus paymentStatus;
    private LocalDateTime paymentTime;
    private String transactionReference;

    public Payment() {
        this.paymentStatus = PaymentStatus.PENDING;
    }

    public Payment(
            String paymentId,
            String ticketId,
            String passengerId,
            double amount,
            PaymentMode paymentMode,
            PaymentStatus paymentStatus,
            LocalDateTime paymentTime,
            String transactionReference) {
        this.paymentId = paymentId;
        this.ticketId = ticketId;
        this.passengerId = passengerId;
        this.amount = amount;
        this.paymentMode = paymentMode;
        this.paymentStatus = paymentStatus != null ? paymentStatus : PaymentStatus.PENDING;
        this.paymentTime = paymentTime;
        this.transactionReference = transactionReference;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public String getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(String passengerId) {
        this.passengerId = passengerId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public PaymentMode getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(PaymentMode paymentMode) {
        this.paymentMode = paymentMode;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus != null ? paymentStatus : PaymentStatus.PENDING;
    }

    public LocalDateTime getPaymentTime() {
        return paymentTime;
    }

    public void setPaymentTime(LocalDateTime paymentTime) {
        this.paymentTime = paymentTime;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public boolean isSuccessful() {
        return paymentStatus == PaymentStatus.SUCCESS;
    }

    public boolean isRefunded() {
        return paymentStatus == PaymentStatus.REFUNDED;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Payment)) {
            return false;
        }
        Payment other = (Payment) obj;
        return Objects.equals(paymentId, other.paymentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paymentId);
    }

    @Override
    public String toString() {
        return "Payment{"
                + "paymentId='" + paymentId + '\''
                + ", ticketId='" + ticketId + '\''
                + ", amount=" + RailwayConstants.CURRENCY_SYMBOL + String.format("%.2f", amount)
                + ", mode=" + paymentMode
                + ", status=" + paymentStatus
                + ", time='" + DateUtil.formatDateTime(paymentTime) + '\''
                + '}';
    }
}
