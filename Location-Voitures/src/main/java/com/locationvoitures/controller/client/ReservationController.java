package com.locationvoitures.controller.client;

import com.locationvoitures.model.Car;
import com.locationvoitures.model.User;
import com.locationvoitures.service.ReservationService;
import com.locationvoitures.util.AlertHelper;
import com.locationvoitures.util.SceneRouter;
import com.locationvoitures.util.SessionManager;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ReservationController {

    @FXML private Label carNameLabel;
    @FXML private Label carPriceLabel;
    @FXML private Label carStatusLabel;
    @FXML private Label totalPriceLabel;
    @FXML private Label errorLabel;
    @FXML private Label userNameLabel;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;

    private final ReservationService reservationService = new ReservationService();
    private Car selectedCar;
    private double x = 0, y = 0;

    @FXML
    public void initialize() {
        selectedCar = SessionManager.getInstance().getSelectedCar();

        if (selectedCar == null) {
            SceneRouter.navigate("client/car_list.fxml");
            return;
        }

        // Nom utilisateur
        User user = SessionManager.getInstance().getUser();
        if (user != null) userNameLabel.setText(user.getFullName());

        carNameLabel.setText(selectedCar.getBrand() + " " + selectedCar.getModel()
            + " (" + selectedCar.getYear() + ")");
        carPriceLabel.setText(String.format("%.2f MAD / jour", selectedCar.getDailyPrice()));
        carStatusLabel.setText(selectedCar.getStatus());
        errorLabel.setText("");
        totalPriceLabel.setText("— MAD");

        // Bloquer les dates passées
        startDatePicker.setDayCellFactory(picker -> new javafx.scene.control.DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });
        endDatePicker.setDayCellFactory(picker -> new javafx.scene.control.DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now().plusDays(1)));
            }
        });

        // Calcul live du prix
        startDatePicker.valueProperty().addListener((obs, o, n) -> updatePrice());
        endDatePicker.valueProperty().addListener((obs, o, n) -> updatePrice());

        // Drag window
        Platform.runLater(() -> {
            errorLabel.getScene().getRoot().setOnMousePressed(e -> {
                x = e.getSceneX(); y = e.getSceneY();
            });
            errorLabel.getScene().getRoot().setOnMouseDragged(e -> {
                SceneRouter.getPrimaryStage().setX(e.getScreenX() - x);
                SceneRouter.getPrimaryStage().setY(e.getScreenY() - y);
            });
        });
    }

    private void updatePrice() {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();

        if (start != null && end != null && end.isAfter(start)) {
            long days = ChronoUnit.DAYS.between(start, end);
            double price = reservationService.calculatePrice(selectedCar.getId(), start, end);

            String promo = "";
            if (days >= 30)      promo = " (-20% 🎉)";
            else if (days >= 14) promo = " (-15% 🎉)";
            else if (days >= 7)  promo = " (-10% 🎉)";

            totalPriceLabel.setText(String.format("%.2f MAD%s", price, promo));
            errorLabel.setText("");
        } else {
            totalPriceLabel.setText("— MAD");
        }
    }

    @FXML
    private void handleConfirm() {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();

        if (start == null || end == null) {
            errorLabel.setText("Veuillez choisir les dates.");
            return;
        }
        if (!end.isAfter(start)) {
            errorLabel.setText("La date de fin doit être après la date de début.");
            return;
        }
        if (start.isBefore(LocalDate.now())) {
            errorLabel.setText("La date de début ne peut pas être dans le passé.");
            return;
        }

        SessionManager.getInstance().setPendingStartDate(start);
        SessionManager.getInstance().setPendingEndDate(end);
        SceneRouter.navigate("client/payment.fxml");
    }

    @FXML private void goBack() { SceneRouter.navigate("client/car_list.fxml"); }
    @FXML private void handleClose() { SceneRouter.getPrimaryStage().close(); }
    @FXML private void handleMinimize() { SceneRouter.getPrimaryStage().setIconified(true); }
}