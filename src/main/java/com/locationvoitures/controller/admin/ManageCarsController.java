package com.locationvoitures.controller.admin;

import com.locationvoitures.model.Car;
import com.locationvoitures.service.CarService;
import com.locationvoitures.util.AlertHelper;
import com.locationvoitures.util.SceneRouter;
import com.locationvoitures.util.SessionManager;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

public class ManageCarsController {

    @FXML private VBox carList;
    @FXML private TextField searchField;
    @FXML private TextField brandField;
    @FXML private TextField modelField;
    @FXML private TextField yearField;
    @FXML private TextField plateField;
    @FXML private TextField priceField;
    @FXML private Label formErrorLabel;
    @FXML private Button saveButton;

    private final CarService carService = new CarService();
    private Car editingCar = null;
    private double x = 0, y = 0;

    @FXML
    public void initialize() {
        loadCars(carService.getAllCars());

        searchField.textProperty().addListener((obs, o, n) ->
            loadCars(carService.searchCars(n)));

        Platform.runLater(() -> {
            carList.getScene().getRoot().setOnMousePressed(e -> {
                x = e.getSceneX(); y = e.getSceneY();
            });
            carList.getScene().getRoot().setOnMouseDragged(e -> {
                SceneRouter.getPrimaryStage().setX(e.getScreenX() - x);
                SceneRouter.getPrimaryStage().setY(e.getScreenY() - y);
            });
        });
    }

    private void loadCars(List<Car> cars) {
    carList.getChildren().clear();

    if (cars.isEmpty()) {
        Label empty = new Label("Aucune voiture trouvée.");
        empty.setStyle("-fx-text-fill: #B7C3D7; -fx-font-size: 13px; -fx-padding: 16;");
        carList.getChildren().add(empty);
        return;
    }

    for (Car car : cars) {
        HBox row = new HBox();
        row.setSpacing(0);
        row.setPadding(new Insets(14, 10, 14, 24));
        row.setMaxWidth(Double.MAX_VALUE);
        row.setStyle("-fx-background-color: #05071F; -fx-background-radius: 6;");
        row.setOnMouseEntered(e -> row.setStyle("-fx-background-color: #0d1b2a; -fx-background-radius: 6;"));
        row.setOnMouseExited(e -> row.setStyle("-fx-background-color: #05071F; -fx-background-radius: 6;"));

        Label statusLabel = new Label(switch (car.getStatus()) {
    case "AVAILABLE"   -> "DISPONIBLE";
    case "RENTED"      -> "LOUÉE";
    case "MAINTENANCE" -> "EN MAINTENANCE";
    default            -> car.getStatus();
});        statusLabel.setStyle("-fx-text-fill: " + statusColor(car.getStatus()) + "; -fx-font-size: 13px;");
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(statusLabel, Priority.ALWAYS);

        HBox actions = new HBox(8);
actions.setAlignment(Pos.CENTER);
actions.setPrefWidth(120);
actions.setMinWidth(120);
actions.setMaxWidth(120);

Button editBtn = new Button("✏");
editBtn.setStyle("-fx-background-color: #1e3a5f; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 4; -fx-font-size: 13px; -fx-padding: 5 12 5 12;");
editBtn.setOnAction(e -> fillForm(car));

Button deleteBtn = new Button("🗑");
deleteBtn.setStyle("-fx-background-color: #7c2d12; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 4; -fx-font-size: 13px; -fx-padding: 5 12 5 12;");
deleteBtn.setOnAction(e -> {
    boolean ok = AlertHelper.showConfirm("Supprimer",
        "Supprimer " + car.getBrand() + " " + car.getModel() + " ?");
    if (ok) {
        carService.deleteCar(car.getId());
        loadCars(carService.getAllCars());
    }
});

actions.getChildren().addAll(editBtn, deleteBtn);

        row.getChildren().addAll(
            col(car.getBrand() + " " + car.getModel(), "#e7e5e5", 260),
            col(String.valueOf(car.getYear()),          "#B7C3D7", 80),
            col(car.getLicensePlate(),                  "#B7C3D7", 140),
            col(car.getDailyPrice() + " MAD/j",         "#26bfbc", 140),
            statusLabel,
            actions
        );

        carList.getChildren().add(row);
    }
}

    private void fillForm(Car car) {
        editingCar = car;
        brandField.setText(car.getBrand());
        modelField.setText(car.getModel());
        yearField.setText(String.valueOf(car.getYear()));
        plateField.setText(car.getLicensePlate());
        priceField.setText(String.valueOf(car.getDailyPrice()));
        saveButton.setText("MODIFIER");
        formErrorLabel.setText("");
    }

    @FXML
    private void handleSave() {
        String brand    = brandField.getText().trim();
        String model    = modelField.getText().trim();
        String yearStr  = yearField.getText().trim();
        String plate    = plateField.getText().trim();
        String priceStr = priceField.getText().trim();

        if (brand.isBlank() || model.isBlank() || yearStr.isBlank()
                || plate.isBlank() || priceStr.isBlank()) {
            formErrorLabel.setText("Veuillez remplir tous les champs.");
            return;
        }

        try {
            int year = Integer.parseInt(yearStr);
            double price = Double.parseDouble(priceStr);

            Car car = editingCar != null ? editingCar : new Car();
            car.setBrand(brand);
            car.setModel(model);
            car.setYear(year);
            car.setLicensePlate(plate);
            car.setDailyPrice(price);

            boolean success = editingCar != null
                ? carService.updateCar(car)
                : carService.addCar(car);

            if (success) {
                String msg = editingCar != null ? "Voiture modifiée !" : "Voiture ajoutée !";
                clearForm();
                loadCars(carService.getAllCars());
                formErrorLabel.setStyle("-fx-text-fill: #26bfbc;");
                formErrorLabel.setText(msg);
                editingCar = null;
            } else {
                formErrorLabel.setText("Erreur lors de la sauvegarde.");
            }
        } catch (NumberFormatException e) {
            formErrorLabel.setText("Année et prix doivent être des nombres.");
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
        editingCar = null;
    }

    private void clearForm() {
        brandField.clear();
        modelField.clear();
        yearField.clear();
        plateField.clear();
        priceField.clear();
        saveButton.setText("AJOUTER");
        formErrorLabel.setText("");
        formErrorLabel.setStyle("-fx-text-fill: #fa5f7e;");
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
            case "AVAILABLE"   -> "#26bfbc";
            case "RENTED"      -> "#fa5f7e";
            case "MAINTENANCE" -> "#fbbf24";
            default            -> "#e7e5e5";
        };
    }

    @FXML private void goBack() { SceneRouter.navigate("admin/admin_dashboard.fxml"); }
    @FXML private void showCars() { SceneRouter.navigate("admin/manage_cars.fxml"); }
    @FXML private void showReservations() { SceneRouter.navigate("admin/manage_reservations.fxml"); }
    @FXML private void showClients() { SceneRouter.navigate("admin/manage_clients.fxml"); }

    @FXML private void handleLogout() {
        boolean confirm = AlertHelper.showConfirm("Déconnexion",
            "Voulez-vous vous déconnecter ?");
        if (confirm) {
            SessionManager.getInstance().logout();
            SceneRouter.navigate("auth/login.fxml");
        }
    }

    @FXML private void handleClose() { SceneRouter.getPrimaryStage().close(); }
    @FXML private void handleMinimize() { SceneRouter.getPrimaryStage().setIconified(true); }
}