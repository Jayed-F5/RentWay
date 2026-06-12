package com.locationvoitures.dao;

import com.locationvoitures.model.Car;
import com.locationvoitures.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarDAO {

    public boolean save(Car car) {
        String sql = "INSERT INTO cars (brand, model, year, license_plate, daily_price, status, description) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, car.getBrand());
            stmt.setString(2, car.getModel());
            stmt.setInt(3, car.getYear());
            stmt.setString(4, car.getLicensePlate());
            stmt.setDouble(5, car.getDailyPrice());
            stmt.setString(6, car.getStatus());
            stmt.setString(7, car.getDescription());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        car.setId(generatedKeys.getInt(1));
                        System.out.println("Car saved successfully with ID: " + car.getId());
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saving car: " + e.getMessage());
        }
        return false;
    }

    public List<Car> findAll() {
        List<Car> cars = new ArrayList<>();
        String sql = "SELECT * FROM cars";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Car car = new Car();
                car.setId(rs.getInt("id"));
                car.setBrand(rs.getString("brand"));
                car.setModel(rs.getString("model"));
                car.setYear(rs.getInt("year"));
                car.setLicensePlate(rs.getString("license_plate"));
                car.setDailyPrice(rs.getDouble("daily_price"));
                car.setStatus(rs.getString("status"));
                car.setDescription(rs.getString("description"));
                cars.add(car);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching cars: " + e.getMessage());
        }
        return cars;
    }

    public List<Car> findAvailable() {
        List<Car> cars = new ArrayList<>();
        String sql = "SELECT * FROM cars WHERE status = 'AVAILABLE'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Car car = new Car();
                car.setId(rs.getInt("id"));
                car.setBrand(rs.getString("brand"));
                car.setModel(rs.getString("model"));
                car.setYear(rs.getInt("year"));
                car.setLicensePlate(rs.getString("license_plate"));
                car.setDailyPrice(rs.getDouble("daily_price"));
                car.setStatus(rs.getString("status"));
                car.setDescription(rs.getString("description"));
                cars.add(car);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching available cars: " + e.getMessage());
        }
        return cars;
    }

    public Car findById(int id) {
        String sql = "SELECT * FROM cars WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Car car = new Car();
                    car.setId(rs.getInt("id"));
                    car.setBrand(rs.getString("brand"));
                    car.setModel(rs.getString("model"));
                    car.setYear(rs.getInt("year"));
                    car.setLicensePlate(rs.getString("license_plate"));
                    car.setDailyPrice(rs.getDouble("daily_price"));
                    car.setStatus(rs.getString("status"));
                    car.setDescription(rs.getString("description"));
                    return car;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding car: " + e.getMessage());
        }
        return null;
    }

    public int countAvailable() {
        String sql = "SELECT COUNT(*) as count FROM cars WHERE status = 'AVAILABLE'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            System.err.println("Error counting cars: " + e.getMessage());
        }
        return 0;
    }

    public boolean update(Car car) {
    String sql = "UPDATE cars SET brand=?, model=?, year=?, license_plate=?, daily_price=?, status=?, image_path=?, description=? WHERE id=?";
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, car.getBrand());
        stmt.setString(2, car.getModel());
        stmt.setInt(3, car.getYear());
        stmt.setString(4, car.getLicensePlate());
        stmt.setDouble(5, car.getDailyPrice());
        stmt.setString(6, car.getStatus());
        stmt.setString(7, car.getImagePath());
        stmt.setString(8, car.getDescription());
        stmt.setInt(9, car.getId());
        return stmt.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

public boolean delete(int id) {
    String sql = "DELETE FROM cars WHERE id=?";
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, id);
        return stmt.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
}