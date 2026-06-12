package com.locationvoitures.dao;

import com.locationvoitures.model.Payment;
import com.locationvoitures.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    public boolean save(Payment payment) {
        String sql = "INSERT INTO payments (reservation_id, amount, method, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, payment.getReservationId());
            stmt.setDouble(2, payment.getAmount());
            stmt.setString(3, payment.getMethod());
            stmt.setString(4, payment.getStatus());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        payment.setId(generatedKeys.getInt(1));
                        System.out.println("Payment saved with ID: " + payment.getId());
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saving payment: " + e.getMessage());
        }
        return false;
    }

    public Payment findById(int id) {
        String sql = "SELECT * FROM payments WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding payment: " + e.getMessage());
        }
        return null;
    }

    public List<Payment> findByReservationId(int reservationId) {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE reservation_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, reservationId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding payments by reservation: " + e.getMessage());
        }
        return payments;
    }

    public List<Payment> findAll() {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                payments.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching payments: " + e.getMessage());
        }
        return payments;
    }

    public double getTotalRevenue() {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM payments WHERE status = 'SUCCESS'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Error calculating revenue: " + e.getMessage());
        }
        return 0;
    }

    // ─────────────────────────────────────────────
    //  NOUVELLES MÉTHODES
    // ─────────────────────────────────────────────

    /**
     * Met à jour le status du payment lié à une réservation.
     * Utilisé pour : CASH refusé → FAILED, CASH confirmé → SUCCESS,
     *                Stripe annulé → FAILED.
     */
    public boolean updateStatusByReservation(int reservationId, String newStatus) {
        String sql = "UPDATE payments SET status = ? WHERE reservation_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newStatus);
            stmt.setInt(2, reservationId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating payment status: " + e.getMessage());
        }
        return false;
    }

    /**
     * Marque le paiement Stripe comme SUCCESS et enregistre l'ID Stripe.
     * Appelé après confirmation du paiement en ligne.
     */
    public boolean updateStripeSuccess(int reservationId, String stripePaymentId) {
        String sql = "UPDATE payments SET status = 'SUCCESS', stripe_payment_id = ?, paid_at = NOW() " +
                     "WHERE reservation_id = ? AND method = 'CARD'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, stripePaymentId);
            stmt.setInt(2, reservationId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating Stripe payment: " + e.getMessage());
        }
        return false;
    }

    // ─────────────────────────────────────────────
    //  HELPER PRIVÉ
    // ─────────────────────────────────────────────

    /**
     * Mappe un ResultSet vers un objet Payment.
     * Centralisé pour éviter la duplication dans chaque méthode.
     */
    private Payment mapRow(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getInt("id"));
        p.setReservationId(rs.getInt("reservation_id"));
        p.setAmount(rs.getDouble("amount"));
        p.setMethod(rs.getString("method"));
        p.setStripePaymentId(rs.getString("stripe_payment_id"));
        p.setStatus(rs.getString("status"));

        Timestamp paidAt = rs.getTimestamp("paid_at");
        if (paidAt != null) {
            p.setPaidAt(paidAt.toLocalDateTime());
        }

        return p;
    }
}