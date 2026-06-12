package com.locationvoitures.service;

import com.locationvoitures.dao.PaymentDAO;
import com.locationvoitures.model.Payment;
import java.util.List;

public class PaymentService {

    private final PaymentDAO paymentDAO = new PaymentDAO();

    public List<Payment> getPaymentsForReservation(int reservationId) {
        return paymentDAO.findByReservationId(reservationId);
    }

    public List<Payment> getAllPayments() {
        return paymentDAO.findAll();
    }

    public double getTotalRevenue() {
        return paymentDAO.getTotalRevenue();
    }
}