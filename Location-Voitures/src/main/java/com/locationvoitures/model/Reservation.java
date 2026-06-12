package com.locationvoitures.model;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Reservation {
    private int id;
    private int clientId;
    private int carId;
    private LocalDate startDate;
    private LocalDate endDate;
    private double totalPrice;
    private String status;
    private LocalDateTime createdAt;

    public Reservation() {}

    public Reservation(int clientId, int carId, LocalDate startDate, LocalDate endDate) {
        this.clientId = clientId;
        this.carId = carId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = "PENDING";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public int getCarId() { return carId; }
    public void setCarId(int carId) { this.carId = carId; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public long getDurationDays() {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    public double calculatePrice(double dailyPrice) {
        long days = getDurationDays();
        if (days <= 0) days = 1;
        return days * dailyPrice;
    }

    // Ajouter dans Reservation.java
private String paymentMethod; // champ transient, rempli par jointure DAO

public String getPaymentMethod() { return paymentMethod; }
public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    @Override
    public String toString() {
        return "Reservation{" + "id=" + id + ", status='" + status + '\'' + '}';
    }
}