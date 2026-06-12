package com.locationvoitures.controller.admin;

import com.locationvoitures.dao.PaymentDAO;
import com.locationvoitures.dao.UserDAO;
import com.locationvoitures.model.Car;
import com.locationvoitures.model.Reservation;
import com.locationvoitures.model.User;
import com.locationvoitures.service.CarService;
import com.locationvoitures.service.ReservationService;
import com.locationvoitures.util.AlertHelper;
import com.locationvoitures.util.SceneRouter;
import com.locationvoitures.util.SessionManager;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;

import java.util.List;

public class AdminDashboardController {

    @FXML private Label totalCarsLabel;
    @FXML private Label availableCarsLabel;
    @FXML private Label totalReservationsLabel;
    @FXML private Label pendingReservationsLabel;
    @FXML private Label totalClientsLabel;
    @FXML private Label adminNameLabel;
    @FXML private VBox reservationList;
    @FXML private VBox clientList;

    private final UserDAO userDAO = new UserDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final CarService carService = new CarService();
    private final ReservationService reservationService = new ReservationService();
    private double x = 0, y = 0;

    @FXML
    public void initialize() {
        if (!SessionManager.getInstance().isAdmin()) {
            SceneRouter.navigate("auth/login.fxml");
            return;
        }

        User admin = SessionManager.getInstance().getUser();
        if (admin != null) adminNameLabel.setText(admin.getFullName());

        loadStats();
        loadReservations();
        loadClients();

        Platform.runLater(() -> {
            reservationList.getScene().getRoot().setOnMousePressed(e -> {
                x = e.getSceneX(); y = e.getSceneY();
            });
            reservationList.getScene().getRoot().setOnMouseDragged(e -> {
                SceneRouter.getPrimaryStage().setX(e.getScreenX() - x);
                SceneRouter.getPrimaryStage().setY(e.getScreenY() - y);
            });
        });
    }

    private void loadStats() {
        List<Car> allCars = carService.getAllCars();
        List<Car> availableCars = carService.getAvailableCars();
        List<Reservation> allReservations = reservationService.getAllReservations();
        List<User> allClients = userDAO.findAllClients();

        long pending = allReservations.stream()
            .filter(r -> r.getStatus().equals("PENDING")).count();

        totalCarsLabel.setText(String.valueOf(allCars.size()));
        availableCarsLabel.setText(String.valueOf(availableCars.size()));
        totalReservationsLabel.setText(String.valueOf(allReservations.size()));
        pendingReservationsLabel.setText(String.valueOf(pending));
        totalClientsLabel.setText(String.valueOf(allClients.size()));
    }

    private void loadReservations() {
        reservationList.getChildren().clear();
        List<Reservation> reservations = reservationService.getAllReservations();

        if (reservations.isEmpty()) {
            Label empty = new Label("Aucune réservation.");
            empty.setStyle("-fx-text-fill: #B7C3D7; -fx-font-size: 13px; -fx-padding: 16;");
            reservationList.getChildren().add(empty);
            return;
        }

        for (Reservation r : reservations) {
            HBox row = new HBox();
            row.setSpacing(0);
            row.setPadding(new Insets(14, 10, 14, 24));
            row.setMaxWidth(Double.MAX_VALUE);
            row.setStyle("-fx-background-color: #05071F; -fx-background-radius: 6;");
            row.setOnMouseEntered(e -> row.setStyle("-fx-background-color: #0d1b2a; -fx-background-radius: 6;"));
            row.setOnMouseExited(e -> row.setStyle("-fx-background-color: #05071F; -fx-background-radius: 6;"));

            User client = userDAO.findById(r.getClientId());
            String clientName = client != null ? client.getFullName() : "Client #" + r.getClientId();

            Car car = carService.getCarById(r.getCarId());
            String carName = car != null ? car.getBrand() + " " + car.getModel() : "Voiture #" + r.getCarId();

            String statusText = switch (r.getStatus()) {
                case "PENDING"   -> "⏳ EN ATTENTE";
                case "CONFIRMED" -> "✓ CONFIRMÉE";
                case "CANCELLED" -> "✕ ANNULÉE";
                case "COMPLETED" -> "✔ TERMINÉE";
                default          -> r.getStatus();
            };

            Label idLabel     = col("#" + r.getId(),                                   "#475569", 60);
            Label clientLabel = col(clientName,                                         "#e7e5e5", 260);
            Label carLabel    = col(carName,                                            "#B7C3D7", 200);
            Label startLabel  = col(r.getStartDate().toString(),                        "#B7C3D7", 140);
            Label endLabel    = col(r.getEndDate().toString(),                          "#B7C3D7", 140);
            Label priceLabel  = col(String.format("%.2f MAD", r.getTotalPrice()),       "#26bfbc", 140);
            Label statusLabel = col(statusText,                                         statusColor(r.getStatus()), 100);

            row.getChildren().addAll(idLabel, clientLabel, carLabel,
                startLabel, endLabel, priceLabel, statusLabel);
                // 🔥 ONLY this column expands
HBox.setHgrow(carLabel, Priority.ALWAYS);
carLabel.setMaxWidth(Double.MAX_VALUE);

                HBox.setHgrow(carLabel, Priority.ALWAYS);
HBox.setHgrow(startLabel, Priority.ALWAYS);
HBox.setHgrow(endLabel, Priority.ALWAYS);
HBox.setHgrow(priceLabel, Priority.ALWAYS);
HBox.setHgrow(statusLabel, Priority.ALWAYS);

            HBox actions = new HBox(6);
            actions.setAlignment(Pos.CENTER_LEFT);
            actions.setPrefWidth(100);
actions.setMinWidth(100);
actions.setMaxWidth(100);

            if ("PENDING".equals(r.getStatus()) && "CASH".equals(r.getPaymentMethod())) {
                Button confirmBtn = new Button("✓");
                confirmBtn.setStyle("-fx-background-color: #065f46; -fx-text-fill: white; " +
                    "-fx-cursor: hand; -fx-background-radius: 4; -fx-font-size: 12px; -fx-padding: 5 12 5 12;");
                confirmBtn.setOnAction(e -> {
                    boolean ok = AlertHelper.showConfirm("Confirmer",
                        "Confirmer la réservation CASH #" + r.getId() + " ?");
                    if (ok) {
                        reservationService.confirmCashReservation(r.getId());
                        loadStats(); loadReservations();
                    }
                });

                Button refuseBtn = new Button("✕");
                refuseBtn.setStyle("-fx-background-color: #7c2d12; -fx-text-fill: white; " +
                    "-fx-cursor: hand; -fx-background-radius: 4; -fx-font-size: 12px; -fx-padding: 5 12 5 12;");
                refuseBtn.setOnAction(e -> {
                    boolean ok = AlertHelper.showConfirm("Refuser",
                        "Refuser la réservation #" + r.getId() + " ?");
                    if (ok) {
                        reservationService.refuseCashReservation(r.getId());
                        loadStats(); loadReservations();
                    }
                });
                actions.getChildren().addAll(confirmBtn, refuseBtn);

            } else if ("CONFIRMED".equals(r.getStatus())) {
                Button completeBtn = new Button("✓");
                completeBtn.setStyle("-fx-background-color: #2a73ff; -fx-text-fill: white; " +
                    "-fx-cursor: hand; -fx-background-radius: 4; -fx-font-size: 12px; -fx-padding: 5 12 5 12;");
                completeBtn.setOnAction(e -> {
                    boolean ok = AlertHelper.showConfirm("Terminer",
                        "Terminer la réservation #" + r.getId() + " ?\nLa voiture sera remise disponible.");
                    if (ok) {
                        reservationService.completeReservation(r.getId());
                        loadStats(); loadReservations();
                    }
                });

                Button cancelBtn = new Button("✕");
                cancelBtn.setStyle("-fx-background-color: #374151; -fx-text-fill: white; " +
                    "-fx-cursor: hand; -fx-background-radius: 4; -fx-font-size: 12px; -fx-padding: 5 12 5 12;");
                cancelBtn.setOnAction(e -> {
                    boolean ok = AlertHelper.showConfirm("Annuler",
                        "Annuler la réservation #" + r.getId() + " ?");
                    if (ok) {
                        reservationService.cancelReservation(r.getId());
                        loadStats(); loadReservations();
                    }
                });
                actions.getChildren().addAll(completeBtn, cancelBtn);
            }

            row.getChildren().add(actions);
            reservationList.getChildren().add(row);
        }
    }

    private void loadClients() {
        clientList.getChildren().clear();
        List<User> clients = userDAO.findAllClients();

        if (clients.isEmpty()) {
            Label empty = new Label("Aucun client inscrit.");
            empty.setStyle("-fx-text-fill: #B7C3D7; -fx-font-size: 13px; -fx-padding: 16;");
            clientList.getChildren().add(empty);
            return;
        }

        for (User client : clients) {
            HBox row = new HBox();
            row.setSpacing(0);
            row.setPadding(new Insets(14, 10, 14, 24));
            row.setMaxWidth(Double.MAX_VALUE);
            row.setStyle("-fx-background-color: #05071F; -fx-background-radius: 6;");
            row.setOnMouseEntered(e -> row.setStyle("-fx-background-color: #0d1b2a; -fx-background-radius: 6;"));
            row.setOnMouseExited(e -> row.setStyle("-fx-background-color: #05071F; -fx-background-radius: 6;"));

            String date = client.getCreatedAt() != null
                ? client.getCreatedAt().toLocalDate().toString() : "—";

            Label dateLabel = col(date, "#475569", 150);
            HBox.setHgrow(dateLabel, Priority.ALWAYS);
            dateLabel.setMaxWidth(Double.MAX_VALUE);
            row.getChildren().addAll(
                col("#" + client.getId(),                                 "#475569", 50),
                col(client.getFullName(),                                 "#e7e5e5", 300),
                col(client.getEmail(),                                    "#B7C3D7", 340),
                col(client.getPhone() != null ? client.getPhone() : "—", "#B7C3D7", 200),
                dateLabel
            );

            clientList.getChildren().add(row);
        }
    }

    private Label col(String text, String color, double width) {
    Label l = new Label(text);
    l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px;");
    l.setPrefWidth(width);
    l.setMinWidth(width);
    l.setMaxWidth(width); // 🔒 lock width by default
    return l;
}

    private String statusColor(String status) {
        return switch (status) {
            case "CONFIRMED" -> "#26bfbc";
            case "PENDING"   -> "#f59e0b";
            case "CANCELLED" -> "#de0000";
            case "COMPLETED" -> "#2a73ff";
            default          -> "#e7e5e5";
        };
    }

    @FXML private void showDashboard()    { SceneRouter.navigate("admin/admin_dashboard.fxml"); }
    @FXML private void showCars()         { SceneRouter.navigate("admin/manage_cars.fxml"); }
    @FXML private void showReservations() { SceneRouter.navigate("admin/manage_reservations.fxml"); }
    @FXML private void showClients()      { SceneRouter.navigate("admin/manage_clients.fxml"); }

    @FXML private void handleLogout() {
        boolean confirm = AlertHelper.showConfirm("Déconnexion", "Voulez-vous vous déconnecter ?");
        if (confirm) {
            SessionManager.getInstance().logout();
            SceneRouter.navigate("auth/login.fxml");
        }
    }

    @FXML private void handleClose()    { SceneRouter.getPrimaryStage().close(); }
    @FXML private void handleMinimize() { SceneRouter.getPrimaryStage().setIconified(true); }
}