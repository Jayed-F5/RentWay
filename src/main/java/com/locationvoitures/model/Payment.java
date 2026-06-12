package com.locationvoitures.model;
import java.time.LocalDateTime;

public class Payment {
    private int id;
    private int reservationId;
    private double amount;
    private String method;
    private String stripePaymentId;
    private String status;
    private LocalDateTime paidAt;

    public Payment() {}

    public Payment(int reservationId, double amount, String method) {
        this.reservationId = reservationId;
        this.amount = amount;
        this.method = method;
        this.status = "PENDING";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getReservationId() { return reservationId; }
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getStripePaymentId() { return stripePaymentId; }
    public void setStripePaymentId(String stripePaymentId) { this.stripePaymentId = stripePaymentId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }

    @Override
    public String toString() {
        return "Payment{" + "id=" + id + ", amount=" + amount + ", status='" + status + '\'' + '}';
    }
}