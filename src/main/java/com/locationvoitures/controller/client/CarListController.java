package com.locationvoitures.controller.client;

import com.locationvoitures.model.Car;
import com.locationvoitures.model.User;
import com.locationvoitures.service.CarService;
import com.locationvoitures.util.AlertHelper;
import com.locationvoitures.util.SceneRouter;
import com.locationvoitures.util.SessionManager;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class CarListController {

    @FXML private VBox carList;
    @FXML private TextField searchField;
    @FXML private Label welcomeLabel;
    @FXML private Label topBarNameLabel;

    private final CarService carService = new CarService();
    private double x = 0, y = 0;

    @FXML
    public void initialize() {
        User user = SessionManager.getInstance().getUser();
        if (user != null) {
            welcomeLabel.setText(user.getFullName());
            topBarNameLabel.setText(user.getFullName());
        }

        loadCars(carService.getAvailableCars());

        searchField.textProperty().addListener((obs, oldVal, newVal) ->
            loadCars(carService.searchCars(newVal)));

        Platform.runLater(() -> {
            searchField.getScene().getRoot().setOnMousePressed(e -> {
                x = e.getSceneX();
                y = e.getSceneY();
            });
            searchField.getScene().getRoot().setOnMouseDragged(e -> {
                SceneRouter.getPrimaryStage().setX(e.getScreenX() - x);
                SceneRouter.getPrimaryStage().setY(e.getScreenY() - y);
            });
        });
    }

    private void loadCars(List<Car> cars) {
        carList.getChildren().clear();

        if (cars.isEmpty()) {
            Label empty = new Label("Aucune voiture disponible.");
            empty.setStyle("-fx-text-fill: #B7C3D7; -fx-font-size: 13px;");
            carList.getChildren().add(empty);
            return;
        }

        for (Car car : cars) {
            HBox row = new HBox();
            row.setSpacing(0);
            row.setPadding(new Insets(16, 20, 16, 24));
            row.setStyle("-fx-background-color: #05071F; -fx-background-radius: 6; -fx-cursor: hand;");

            Label brand  = styledLabel(car.getBrand() + " " + car.getModel(), "#e7e5e5", 600);
            Label year   = styledLabel(String.valueOf(car.getYear()), "#B7C3D7", 200);
            Label plate  = styledLabel(car.getLicensePlate(), "#B7C3D7", 250);
            Label price  = styledLabel(car.getDailyPrice() + " MAD/j", "#26bfbc", 250);
            Label status = styledLabel("DISPONIBLE", "#22c55e", 200);

            row.getChildren().addAll(brand, year, plate, price, status);

            row.setOnMouseEntered(e -> row.setStyle(
                "-fx-background-color: #0d1b2a; -fx-background-radius: 6; -fx-cursor: hand;"));
            row.setOnMouseExited(e -> row.setStyle(
                "-fx-background-color: #05071F; -fx-background-radius: 6; -fx-cursor: hand;"));

            row.setOnMouseClicked(e -> handleReserve(car));
            carList.getChildren().add(row);
        }
    }

    private Label styledLabel(String text, String color, double width) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 14px;");
        l.setPrefWidth(width);
        return l;
    }

    private void handleReserve(Car car) {
        SessionManager.getInstance().setSelectedCar(car);
        SceneRouter.navigate("client/reservation_form.fxml");
    }

    @FXML private void goBack()           { SceneRouter.navigate("client/client_dashboard.fxml"); }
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