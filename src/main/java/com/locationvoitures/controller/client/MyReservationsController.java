package com.locationvoitures.controller.client;

import com.locationvoitures.model.Car;
import com.locationvoitures.model.Reservation;
import com.locationvoitures.model.User;
import com.locationvoitures.service.CarService;
import com.locationvoitures.service.ReservationService;
import com.locationvoitures.util.AlertHelper;
import com.locationvoitures.util.SceneRouter;
import com.locationvoitures.util.SessionManager;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class MyReservationsController {

    @FXML private Label welcomeLabel;
    @FXML private Label topBarNameLabel;
    @FXML private Label countLabel;
    @FXML private ComboBox<String> filterStatus;
    @FXML private VBox reservationList;

    private final ReservationService reservationService = new ReservationService();
    private final CarService carService = new CarService();
    private List<Reservation> allReservations;
    private double x = 0, y = 0;

    @FXML
    public void initialize() {
        User user = SessionManager.getInstance().getUser();
        if (user == null) {
            SceneRouter.navigate("auth/login.fxml");
            return;
        }

        welcomeLabel.setText(user.getFullName());
        topBarNameLabel.setText(user.getFullName());

        filterStatus.setItems(FXCollections.observableArrayList(
            "TOUS", "EN ATTENTE", "CONFIRMÉE", "ANNULÉE", "TERMINÉE"));
        filterStatus.setValue("TOUS");
        filterStatus.valueProperty().addListener((obs, o, n) -> applyFilter());

        allReservations = reservationService.getClientReservations(user.getId());
        applyFilter();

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

    private void applyFilter() {
        String sf = filterStatus.getValue();

        List<Reservation> filtered = allReservations.stream()
            .filter(r -> "TOUS".equals(sf) ||
                ("EN ATTENTE".equals(sf) && "PENDING".equals(r.getStatus())) ||
                ("CONFIRMÉE".equals(sf)  && "CONFIRMED".equals(r.getStatus())) ||
                ("ANNULÉE".equals(sf)    && "CANCELLED".equals(r.getStatus())) ||
                ("TERMINÉE".equals(sf)   && "COMPLETED".equals(r.getStatus())))
            .toList();

        countLabel.setText(filtered.size() + " réservation(s)");
        renderList(filtered);
    }

    private void renderList(List<Reservation> reservations) {
        reservationList.getChildren().clear();

        if (reservations.isEmpty()) {
            Label empty = new Label("Aucune réservation trouvée.");
            empty.setStyle("-fx-text-fill: #B7C3D7; -fx-font-size: 13px; -fx-padding: 20;");
            reservationList.getChildren().add(empty);
            return;
        }

        for (Reservation r : reservations) {
            HBox row = new HBox();
            row.setSpacing(0);
            row.setPadding(new Insets(16, 10, 16, 24));
            row.setStyle("-fx-background-color: #05071F; -fx-background-radius: 6;");
            row.setOnMouseEntered(e -> row.setStyle("-fx-background-color: #0d1b2a; -fx-background-radius: 6;"));
            row.setOnMouseExited(e -> row.setStyle("-fx-background-color: #05071F; -fx-background-radius: 6;"));

            Car car = carService.getCarById(r.getCarId());
            String carName = car != null
                ? car.getBrand() + " " + car.getModel() + " (" + car.getYear() + ")"
                : "Voiture #" + r.getCarId();

            Label carLabel   = styledLabel(carName,                                    "#e7e5e5", 550);
            Label startLabel = styledLabel(r.getStartDate().toString(),                "#B7C3D7", 230);
            Label endLabel   = styledLabel(r.getEndDate().toString(),                  "#B7C3D7", 230);
            Label daysLabel  = styledLabel(r.getDurationDays() + " j",                "#B7C3D7", 150);
            Label priceLabel = styledLabel(String.format("%.2f MAD", r.getTotalPrice()), "#26bfbc", 200);

            String statusText = switch (r.getStatus()) {
                case "PENDING"   -> "CASH".equals(r.getPaymentMethod())
                                    ? "⏳ EN ATTENTE ADMIN" : "⏳ EN ATTENTE";
                case "CONFIRMED" -> "✓ CONFIRMÉE";
                case "CANCELLED" -> "✕ ANNULÉE";
                case "COMPLETED" -> "✔ TERMINÉE";
                default          -> r.getStatus();
            };

            Label statusLabel = styledLabel(statusText, statusColor(r.getStatus()), 200);
            row.getChildren().addAll(carLabel, startLabel, endLabel, daysLabel, priceLabel, statusLabel);
            reservationList.getChildren().add(row);
        }
    }

    private Label styledLabel(String text, String color, double width) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px;");
        l.setPrefWidth(width);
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

    @FXML private void showDashboard()    { SceneRouter.navigate("client/client_dashboard.fxml"); }
    @FXML private void showCars()         { SceneRouter.navigate("client/car_list.fxml"); }
    @FXML private void showReservations() { SceneRouter.navigate("client/my_reservations.fxml"); }
    @FXML private void showProfile()      { SceneRouter.navigate("client/profile.fxml"); }

    @FXML private void handleLogout() {
        boolean confirm = AlertHelper.showConfirm("Déconnexion",
            "Voulez-vous vraiment vous déconnecter ?");
        if (confirm) {
            SessionManager.getInstance().logout();
            SceneRouter.navigate("auth/login.fxml");
        }
    }

    @FXML private void handleClose()    { SceneRouter.getPrimaryStage().close(); }
    @FXML private void handleMinimize() { SceneRouter.getPrimaryStage().setIconified(true); }
}