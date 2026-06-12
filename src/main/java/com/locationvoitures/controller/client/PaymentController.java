package com.locationvoitures.controller.client;

import com.locationvoitures.model.Car;
import com.locationvoitures.service.ReservationService;
import com.locationvoitures.util.AlertHelper;
import com.locationvoitures.util.SceneRouter;
import com.locationvoitures.util.SessionManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.time.LocalDate;

public class PaymentController {

    @FXML private Label carLabel;
    @FXML private Label datesLabel;
    @FXML private Label totalLabel;
    @FXML private Label errorLabel;

    private final ReservationService reservationService = new ReservationService();

    private Car selectedCar;
    private LocalDate startDate;
    private LocalDate endDate;
    private double totalPrice;

    private double x = 0, y = 0;

    @FXML
    public void initialize() {
        selectedCar = SessionManager.getInstance().getSelectedCar();
        startDate   = SessionManager.getInstance().getPendingStartDate();
        endDate     = SessionManager.getInstance().getPendingEndDate();

        if (selectedCar == null || startDate == null || endDate == null) {
            AlertHelper.showError("Erreur", "Aucune réservation en cours.");
            SceneRouter.navigate("client/car_list.fxml");
            return;
        }

        totalPrice = reservationService.calculatePrice(selectedCar.getId(), startDate, endDate);

        carLabel.setText(selectedCar.getBrand() + " " + selectedCar.getModel()
            + " (" + selectedCar.getYear() + ")");
        datesLabel.setText(startDate + "  →  " + endDate);
        totalLabel.setText(String.format("%.2f MAD", totalPrice));
        errorLabel.setText("");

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

    @FXML
    private void payCash() {
        boolean confirm = AlertHelper.showConfirm(
            "Confirmer la demande",
            "Voiture  : " + selectedCar.getBrand() + " " + selectedCar.getModel() + "\n" +
            "Dates    : " + startDate + " → " + endDate + "\n" +
            "Montant  : " + String.format("%.2f", totalPrice) + " MAD\n\n" +
            "⚠ Un administrateur devra valider votre demande.");

        if (!confirm) return;

        try {
            int userId = SessionManager.getInstance().getUser().getId();
            boolean saved = reservationService.reserveWithCash(
                userId, selectedCar.getId(), startDate, endDate);

            if (saved) {
                SessionManager.getInstance().clearPendingDates();
                AlertHelper.showInfo("Demande envoyée ✓",
                    "Votre demande est enregistrée.\n" +
                    "Un administrateur va valider votre réservation.");
                SceneRouter.navigate("client/client_dashboard.fxml");
            } else {
                errorLabel.setText("Erreur lors de l'enregistrement. Réessayez.");
            }
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML private void goBack() { SceneRouter.navigate("client/car_list.fxml"); }
    @FXML private void handleClose() { SceneRouter.getPrimaryStage().close(); }
    @FXML private void handleMinimize() { SceneRouter.getPrimaryStage().setIconified(true); }
}