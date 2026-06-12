package com.locationvoitures.service;

import com.locationvoitures.dao.CarDAO;
import com.locationvoitures.model.Car;

import java.util.List;
import java.util.stream.Collectors;

public class CarService {

    private final CarDAO carDAO = new CarDAO();

    /**
     * Returns all cars in the system (admin use).
     */
    public List<Car> getAllCars() {
        return carDAO.findAll();
    }

    /**
     * Returns only available cars (client use).
     */
    public List<Car> getAvailableCars() {
        return carDAO.findAvailable();
    }

    /**
     * Search available cars by brand or model (case-insensitive).
     */
    public List<Car> searchCars(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAvailableCars();
        }
        String kw = keyword.trim().toLowerCase();
        return getAvailableCars().stream()
            .filter(car ->
                car.getBrand().toLowerCase().contains(kw) ||
                car.getModel().toLowerCase().contains(kw))
            .collect(Collectors.toList());
    }

    /**
     * Get a single car by ID.
     */
    public Car getCarById(int id) {
        return carDAO.findById(id);
    }

    /**
     * Add a new car (admin only).
     */
    public boolean addCar(Car car) {
        if (car.getBrand() == null || car.getBrand().isBlank() ||
            car.getModel() == null || car.getModel().isBlank() ||
            car.getDailyPrice() <= 0) {
            return false;
        }
        car.setStatus("AVAILABLE");
        return carDAO.save(car);
    }

    /**
     * Update an existing car (admin only).
     */
    public boolean updateCar(Car car) {
        if (car.getId() <= 0) return false;
        return carDAO.update(car);
    }

    /**
     * Delete a c
     * .ar by ID (admin only).
     */
    public boolean deleteCar(int id) {
        return carDAO.delete(id);
    }

    /**
     * Change car status (AVAILABLE / RENTED / MAINTENANCE).
     */
    public boolean updateStatus(int carId, String status) {
        Car car = carDAO.findById(carId);
        if (car == null) return false;
        car.setStatus(status);
        return carDAO.update(car);
    }
}