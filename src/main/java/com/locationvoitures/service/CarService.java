package com.locationvoitures.service;

import com.locationvoitures.dao.CarDAO;
import com.locationvoitures.model.Car;

import java.util.List;
import java.util.stream.Collectors;

public class CarService {

    private final CarDAO carDAO = new CarDAO();

    public List<Car> getAllCars() {
        return carDAO.findAll();
    }

    public List<Car> getAvailableCars() {
        return carDAO.findAvailable();
    }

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

    public Car getCarById(int id) {
        return carDAO.findById(id);
    }

    public boolean addCar(Car car) {
        if (car.getBrand() == null || car.getBrand().isBlank() ||
            car.getModel() == null || car.getModel().isBlank() ||
            car.getDailyPrice() <= 0) {
            return false;
        }
        car.setStatus("AVAILABLE");
        return carDAO.save(car);
    }

    public boolean updateCar(Car car) {
        if (car.getId() <= 0) return false;
        return carDAO.update(car);
    }

    public boolean deleteCar(int id) {
        return carDAO.delete(id);
    }

    public boolean updateStatus(int carId, String status) {
        Car car = carDAO.findById(carId);
        if (car == null) return false;
        car.setStatus(status);
        return carDAO.update(car);
    }
}