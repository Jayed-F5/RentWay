package com.locationvoitures.service;

import com.locationvoitures.dao.CarDAO;
import com.locationvoitures.dao.PaymentDAO;
import com.locationvoitures.dao.ReservationDAO;
import com.locationvoitures.model.Car;
import com.locationvoitures.model.Payment;
import com.locationvoitures.model.Reservation;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class ReservationService {

    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final CarDAO carDAO = new CarDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    // ─────────────────────────────────────────────
    //  VALIDATION
    // ─────────────────────────────────────────────

    private String validateReservation(int carId, LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) return "Dates invalides.";
        if (!endDate.isAfter(startDate)) return "La date de fin doit être après la date de début.";
        if (startDate.isBefore(LocalDate.now())) return "La date de début ne peut pas être dans le passé.";

        Car car = carDAO.findById(carId);
        if (car == null) return "Voiture introuvable.";
        if (!car.getStatus().equals("AVAILABLE")) return "Cette voiture n'est plus disponible.";

        // Vérification chevauchement de dates
        if (reservationDAO.hasOverlap(carId, startDate, endDate)) {
            return "Cette voiture est déjà réservée sur ces dates. Choisissez d'autres dates.";
        }

        return null;
    }

    // ─────────────────────────────────────────────
    //  CASH
    // ─────────────────────────────────────────────

    public boolean reserveWithCash(int clientId, int carId,
                                   LocalDate startDate, LocalDate endDate) {
        String error = validateReservation(carId, startDate, endDate);
        if (error != null) throw new IllegalArgumentException(error);

        double totalPrice = calculatePrice(carId, startDate, endDate);
        Reservation reservation = buildReservation(clientId, carId, startDate, endDate, totalPrice, "PENDING");
        boolean saved = reservationDAO.save(reservation);
        if (!saved) return false;

        Payment payment = buildPayment(reservation.getId(), totalPrice, "CASH", "PENDING");
        paymentDAO.save(payment);
        return true;
    }

    // ─────────────────────────────────────────────
    //  ACTIONS ADMIN
    // ─────────────────────────────────────────────

    public boolean confirmCashReservation(int reservationId) {
        Reservation reservation = reservationDAO.findById(reservationId);
        if (reservation == null) return false;
        if (!reservation.getStatus().equals("PENDING")) return false;

        reservation.setStatus("CONFIRMED");
        reservationDAO.update(reservation);

        Car car = carDAO.findById(reservation.getCarId());
        if (car != null) { car.setStatus("RENTED"); carDAO.update(car); }

        paymentDAO.updateStatusByReservation(reservationId, "SUCCESS");
        return true;
    }

    public boolean refuseCashReservation(int reservationId) {
        Reservation reservation = reservationDAO.findById(reservationId);
        if (reservation == null) return false;
        if (!reservation.getStatus().equals("PENDING")) return false;

        reservation.setStatus("CANCELLED");
        reservationDAO.update(reservation);
        paymentDAO.updateStatusByReservation(reservationId, "FAILED");
        return true;
    }

    public boolean cancelReservation(int reservationId) {
        Reservation reservation = reservationDAO.findById(reservationId);
        if (reservation == null) return false;
        if (reservation.getStatus().equals("COMPLETED")) return false;
        if (reservation.getStatus().equals("CANCELLED")) return false;

        reservation.setStatus("CANCELLED");
        boolean updated = reservationDAO.update(reservation);

        if (updated) {
            Car car = carDAO.findById(reservation.getCarId());
            if (car != null && car.getStatus().equals("RENTED")) {
                car.setStatus("AVAILABLE");
                carDAO.update(car);
            }
        }
        return updated;
    }

    public boolean completeReservation(int reservationId) {
        Reservation reservation = reservationDAO.findById(reservationId);
        if (reservation == null) return false;
        if (!reservation.getStatus().equals("CONFIRMED")) return false;

        reservation.setStatus("COMPLETED");
        reservationDAO.update(reservation);

        Car car = carDAO.findById(reservation.getCarId());
        if (car != null) {
            car.setStatus("AVAILABLE");
            carDAO.update(car);
        }
        return true;
    }

    // ─────────────────────────────────────────────
    //  CONSULTATION
    // ─────────────────────────────────────────────

    public List<Reservation> getClientReservations(int clientId) {
        return reservationDAO.findByClientId(clientId);
    }

    public List<Reservation> getAllReservations() {
        return reservationDAO.findAll();
    }

    public List<Reservation> getPendingCashReservations() {
        return reservationDAO.findByMethodAndStatus("CASH", "PENDING");
    }

    // ─────────────────────────────────────────────
    //  CALCUL DE PRIX
    // ─────────────────────────────────────────────

    public double calculatePrice(int carId, LocalDate startDate, LocalDate endDate) {
        Car car = carDAO.findById(carId);
        if (car == null || startDate == null || endDate == null) return 0;

        long days = ChronoUnit.DAYS.between(startDate, endDate);
        double basePrice = days * car.getDailyPrice();

        double discount = 0;
        if (days >= 30)      discount = 0.20;
        else if (days >= 14) discount = 0.15;
        else if (days >= 7)  discount = 0.10;

        return Math.round(basePrice * (1 - discount) * 100.0) / 100.0;
    }

    // ─────────────────────────────────────────────
    //  HELPERS
    // ─────────────────────────────────────────────

    private Reservation buildReservation(int clientId, int carId, LocalDate startDate,
                                          LocalDate endDate, double totalPrice, String status) {
        Reservation r = new Reservation();
        r.setClientId(clientId);
        r.setCarId(carId);
        r.setStartDate(startDate);
        r.setEndDate(endDate);
        r.setTotalPrice(totalPrice);
        r.setStatus(status);
        return r;
    }

    private Payment buildPayment(int reservationId, double amount,
                                  String method, String status) {
        Payment p = new Payment();
        p.setReservationId(reservationId);
        p.setAmount(amount);
        p.setMethod(method);
        p.setStatus(status);
        return p;
    }
}