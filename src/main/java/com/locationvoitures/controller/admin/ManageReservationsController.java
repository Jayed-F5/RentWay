package com.locationvoitures.controller.admin;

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
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

public class ManageReservationsController {

    @FXML private VBox reservationList;
    @FXML private ComboBox<String> filterStatus;
    @FXML private ComboBox<String> filterMethod;
    @FXML private Label statusLabel;

    private final ReservationService reservationService = new ReservationService();
    private final UserDAO userDAO = new UserDAO();
    private final CarService carService = new CarService();
    private List<Reservation> allReservations;
    private double x = 0, y = 0;

    @FXML
    public void initialize() {
        if (!SessionManager.getInstance().isAdmin()) {
            SceneRouter.navigate("auth/login.fxml");
            return;
        }

        filterStatus.setItems(FXCollections.observableArrayList(
    "TOUS", "EN ATTENTE", "CONFIRMÉE", "ANNULÉE", "TERMINÉE"));

        filterMethod.setItems(FXCollections.observableArrayList("TOUS", "ESPÈCES"));
        filterMethod.setValue("TOUS");

        filterStatus.valueProperty().addListener((obs, o, n) -> applyFilters());
        filterMethod.valueProperty().addListener((obs, o, n) -> applyFilters());

        loadReservations();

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

    private void loadReservations() {
        allReservations = reservationService.getAllReservations();
        applyFilters();
    }

    private void applyFilters() {
        String sf = filterStatus.getValue();
        String mf = filterMethod.getValue();

        List<Reservation> filtered = allReservations.stream()
    .filter(r -> "TOUS".equals(sf) ||
        ("EN ATTENTE".equals(sf) && "PENDING".equals(r.getStatus())) ||
        ("CONFIRMÉE".equals(sf)  && "CONFIRMED".equals(r.getStatus())) ||
        ("ANNULÉE".equals(sf)    && "CANCELLED".equals(r.getStatus())) ||
        ("TERMINÉE".equals(sf)   && "COMPLETED".equals(r.getStatus())))
    .filter(r -> "TOUS".equals(mf) ||
        ("ESPÈCES".equals(mf) && "CASH".equals(r.getPaymentMethod())))
    .toList();

        statusLabel.setText(filtered.size() + " réservation(s)");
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
            row.setPadding(new Insets(10, 10, 10, 24));
            row.setMaxWidth(Double.MAX_VALUE);
            row.setStyle("-fx-background-color: #05071F; -fx-background-radius: 6;");
            row.setOnMouseEntered(e -> row.setStyle("-fx-background-color: #0d1b2a; -fx-background-radius: 6;"));
            row.setOnMouseExited(e -> row.setStyle("-fx-background-color: #05071F; -fx-background-radius: 6;"));

            User client = userDAO.findById(r.getClientId());
            String clientName = client != null ? client.getFullName() : "Client #" + r.getClientId();

            Car car = carService.getCarById(r.getCarId());
            String carName = car != null
                ? car.getBrand() + " " + car.getModel()
                : "Voiture #" + r.getCarId();

            String statusText = switch (r.getStatus()) {
                case "PENDING"   -> "⏳ EN ATTENTE";
                case "CONFIRMED" -> "✓ CONFIRMÉE";
                case "CANCELLED" -> "✕ ANNULÉE";
                case "COMPLETED" -> "✔ TERMINÉE";
                default          -> r.getStatus();
            };

            Label carLabel = new Label(carName);
            carLabel.setStyle("-fx-text-fill: #B7C3D7; -fx-font-size: 13px;");
            carLabel.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(carLabel, Priority.ALWAYS);

            Label idLabel     = col("#" + r.getId(),                              "#475569", 50);
            Label clientLabel = col(clientName,                                    "#e7e5e5", 200);
            Label startLabel  = col(r.getStartDate().toString(),                   "#B7C3D7", 110);
            Label endLabel    = col(r.getEndDate().toString(),                     "#B7C3D7", 110);
            Label priceLabel  = col(String.format("%.2f MAD", r.getTotalPrice()),  "#26bfbc", 120);
            Label statusLbl   = col(statusText, statusColor(r.getStatus()),         120);
Label methodLabel = col("CASH".equals(r.getPaymentMethod()) ? "ESPÈCES" : "—", "#B7C3D7", 90);
            HBox actions = new HBox(6);
            actions.setAlignment(Pos.CENTER);
            actions.setPrefWidth(100);
            actions.setMinWidth(100);
            actions.setMaxWidth(100);

            if ("PENDING".equals(r.getStatus()) && "CASH".equals(r.getPaymentMethod())) {
                Button confirmBtn = new Button("✓");
                confirmBtn.setStyle("-fx-background-color: #065f46; -fx-text-fill: white; " +
                    "-fx-cursor: hand; -fx-background-radius: 4; -fx-font-size: 12px; -fx-padding: 5 12 5 12;");
                confirmBtn.setOnAction(e -> {
                    boolean ok = AlertHelper.showConfirm("Confirmer",
                        "Confirmer la réservation #" + r.getId() + " ?");
                    if (ok) { reservationService.confirmCashReservation(r.getId()); loadReservations(); }
                });

                Button refuseBtn = new Button("✕");
                refuseBtn.setStyle("-fx-background-color: #7c2d12; -fx-text-fill: white; " +
                    "-fx-cursor: hand; -fx-background-radius: 4; -fx-font-size: 12px; -fx-padding: 5 12 5 12;");
                refuseBtn.setOnAction(e -> {
                    boolean ok = AlertHelper.showConfirm("Refuser",
                        "Refuser la réservation #" + r.getId() + " ?");
                    if (ok) { reservationService.refuseCashReservation(r.getId()); loadReservations(); }
                });
                actions.getChildren().addAll(confirmBtn, refuseBtn);

            } else if ("CONFIRMED".equals(r.getStatus())) {
                Button completeBtn = new Button("✓");
                completeBtn.setStyle("-fx-background-color: #2a73ff; -fx-text-fill: white; " +
                    "-fx-cursor: hand; -fx-background-radius: 4; -fx-font-size: 12px; -fx-padding: 5 12 5 12;");
                completeBtn.setOnAction(e -> {
                    boolean ok = AlertHelper.showConfirm("Terminer",
                        "Terminer la réservation #" + r.getId() + " ?\nLa voiture sera remise disponible.");
                    if (ok) { reservationService.completeReservation(r.getId()); loadReservations(); }
                });

                Button cancelBtn = new Button("✕");
                cancelBtn.setStyle("-fx-background-color: #374151; -fx-text-fill: white; " +
                    "-fx-cursor: hand; -fx-background-radius: 4; -fx-font-size: 12px; -fx-padding: 5 12 5 12;");
                cancelBtn.setOnAction(e -> {
                    boolean ok = AlertHelper.showConfirm("Annuler",
                        "Annuler la réservation #" + r.getId() + " ?");
                    if (ok) { reservationService.cancelReservation(r.getId()); loadReservations(); }
                });
                actions.getChildren().addAll(completeBtn, cancelBtn);
            }

            row.getChildren().addAll(idLabel, clientLabel, carLabel,
                startLabel, endLabel, priceLabel, statusLbl, methodLabel, actions);
            reservationList.getChildren().add(row);
        }
    }

    private Label col(String text, String color, double width) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px;");
        l.setPrefWidth(width);
        l.setMinWidth(width);
        l.setMaxWidth(width);
        return l;
    }

    private String statusColor(String status) {
        return switch (status) {
            case "CONFIRMED"  -> "#26bfbc";
            case "PENDING"    -> "#f59e0b";
            case "CANCELLED"  -> "#de0000";
            case "COMPLETED"  -> "#2a73ff";
            default           -> "#e7e5e5";
        };
    }

    @FXML private void handleRefresh() { loadReservations(); }
    @FXML private void goBack()          { SceneRouter.navigate("admin/admin_dashboard.fxml"); }
    @FXML private void showCars()        { SceneRouter.navigate("admin/manage_cars.fxml"); }
    @FXML private void showReservations(){ SceneRouter.navigate("admin/manage_reservations.fxml"); }
    @FXML private void showClients()     { SceneRouter.navigate("admin/manage_clients.fxml"); }

    @FXML private void handleLogout() {
        boolean confirm = AlertHelper.showConfirm("Déconnexion", "Voulez-vous vous déconnecter ?");
        if (confirm) { SessionManager.getInstance().logout(); SceneRouter.navigate("auth/login.fxml"); }
    }

    @FXML private void handleClose()    { SceneRouter.getPrimaryStage().close(); }
    @FXML private void handleMinimize() { SceneRouter.getPrimaryStage().setIconified(true); }
}