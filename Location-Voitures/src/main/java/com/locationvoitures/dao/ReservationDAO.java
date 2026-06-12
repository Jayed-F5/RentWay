package com.locationvoitures.dao;

import com.locationvoitures.model.Reservation;
import com.locationvoitures.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    public boolean save(Reservation reservation) {
        String sql = "INSERT INTO reservations (client_id, car_id, start_date, end_date, total_price, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, reservation.getClientId());
            stmt.setInt(2, reservation.getCarId());
            stmt.setDate(3, Date.valueOf(reservation.getStartDate()));
            stmt.setDate(4, Date.valueOf(reservation.getEndDate()));
            stmt.setDouble(5, reservation.getTotalPrice());
            stmt.setString(6, reservation.getStatus());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        reservation.setId(keys.getInt(1));
                        System.out.println("✅ Reservation saved with ID: " + reservation.getId());
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error saving reservation: " + e.getMessage());
        }
        return false;
    }

    public Reservation findById(int id) {
        String sql = "SELECT * FROM reservations WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error finding reservation: " + e.getMessage());
        }
        return null;
    }

    public boolean update(Reservation reservation) {
        String sql = "UPDATE reservations SET status = ?, start_date = ?, end_date = ?, total_price = ? " +
                     "WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, reservation.getStatus());
            stmt.setDate(2, Date.valueOf(reservation.getStartDate()));
            stmt.setDate(3, Date.valueOf(reservation.getEndDate()));
            stmt.setDouble(4, reservation.getTotalPrice());
            stmt.setInt(5, reservation.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error updating reservation: " + e.getMessage());
        }
        return false;
    }

    public List<Reservation> findByClientId(int clientId) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT r.*, p.method AS payment_method " +
                     "FROM reservations r " +
                     "LEFT JOIN payments p ON p.reservation_id = r.id " +
                     "WHERE r.client_id = ? ORDER BY r.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, clientId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Reservation res = mapRow(rs);
                    res.setPaymentMethod(rs.getString("payment_method"));
                    reservations.add(res);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error finding reservations by client: " + e.getMessage());
        }
        return reservations;
    }

    public List<Reservation> findAll() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT r.*, p.method AS payment_method " +
                     "FROM reservations r " +
                     "LEFT JOIN payments p ON p.reservation_id = r.id " +
                     "ORDER BY r.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Reservation res = mapRow(rs);
                res.setPaymentMethod(rs.getString("payment_method"));
                reservations.add(res);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error fetching all reservations: " + e.getMessage());
        }
        return reservations;
    }

    public String getStatus(int reservationId) {
        String sql = "SELECT status FROM reservations WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, reservationId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("status");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error getting reservation status: " + e.getMessage());
        }
        return null;
    }

    public List<Reservation> findByMethodAndStatus(String method, String status) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT r.* FROM reservations r " +
                     "JOIN payments p ON p.reservation_id = r.id " +
                     "WHERE p.method = ? AND r.status = ? " +
                     "ORDER BY r.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, method);
            stmt.setString(2, status);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) reservations.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Error finding reservations by method/status: " + e.getMessage());
        }
        return reservations;
    }

    // ─────────────────────────────────────────────
    //  NOUVEAU — Vérification chevauchement de dates
    // ─────────────────────────────────────────────

    /**
     * Vérifie si une voiture a déjà une réservation active sur les dates données.
     * Active = PENDING ou CONFIRMED.
     * Logique : chevauchement si start_date < endDate ET end_date > startDate.
     */
    public boolean hasOverlap(int carId, LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT COUNT(*) FROM reservations " +
                     "WHERE car_id = ? " +
                     "AND status IN ('PENDING', 'CONFIRMED') " +
                     "AND start_date < ? AND end_date > ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, carId);
            stmt.setDate(2, Date.valueOf(endDate));
            stmt.setDate(3, Date.valueOf(startDate));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error checking overlap: " + e.getMessage());
        }
        return false;
    }

    // ─────────────────────────────────────────────
    //  HELPER PRIVÉ
    // ─────────────────────────────────────────────

    private Reservation mapRow(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id"));
        r.setClientId(rs.getInt("client_id"));
        r.setCarId(rs.getInt("car_id"));
        r.setStartDate(rs.getDate("start_date").toLocalDate());
        r.setEndDate(rs.getDate("end_date").toLocalDate());
        r.setTotalPrice(rs.getDouble("total_price"));
        r.setStatus(rs.getString("status"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) r.setCreatedAt(createdAt.toLocalDateTime());

        return r;
    }
}