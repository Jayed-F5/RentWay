package com.locationvoitures.util;

import com.locationvoitures.model.Car;
import com.locationvoitures.model.User;
import java.time.LocalDate; // ← AJOUTER CET IMPORT

public class SessionManager {
    private static SessionManager instance;
    private User currentUser;
    private Car selectedCar;
    private LocalDate pendingStartDate;
    private LocalDate pendingEndDate;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    public void setUser(User user) {
        this.currentUser = user;
        if (user != null) System.out.println("User logged in: " + user.getEmail());
    }
    public User getUser() { return currentUser; }
    public boolean isLoggedIn() { return currentUser != null; }
    public boolean isAdmin() { return currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole()); }
    public boolean isClient() { return currentUser != null && "CLIENT".equalsIgnoreCase(currentUser.getRole()); }

    public void logout() {
        if (currentUser != null) System.out.println("User logged out: " + currentUser.getEmail());
        currentUser = null;
        selectedCar = null;
        clearPendingDates();
    }

    public void setSelectedCar(Car car) { this.selectedCar = car; }
    public Car getSelectedCar() { return selectedCar; }

    public LocalDate getPendingStartDate() { return pendingStartDate; }
    public void setPendingStartDate(LocalDate date) { this.pendingStartDate = date; }
    public LocalDate getPendingEndDate() { return pendingEndDate; }
    public void setPendingEndDate(LocalDate date) { this.pendingEndDate = date; }
    public void clearPendingDates() {
        this.pendingStartDate = null;
        this.pendingEndDate = null;
    }
}