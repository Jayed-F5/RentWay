package com.locationvoitures.controller.admin;

import com.locationvoitures.dao.UserDAO;
import com.locationvoitures.dao.ReservationDAO;
import com.locationvoitures.model.User;
import com.locationvoitures.util.SceneRouter;
import com.locationvoitures.util.SessionManager;
import com.locationvoitures.util.AlertHelper;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class ManageClientsController {

    @FXML private VBox clientList;
    @FXML private Label countLabel;
    @FXML private TextField searchField;

    private final UserDAO userDAO = new UserDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private List<User> allClients;
    private double x = 0, y = 0;

    @FXML
    public void initialize() {
        if (!SessionManager.getInstance().isAdmin()) {
            SceneRouter.navigate("auth/login.fxml");
            return;
        }

        allClients = userDAO.findAllClients();
        renderClients(allClients);

        // Recherche live
        searchField.textProperty().addListener((obs, o, n) -> {
            if (n == null || n.isBlank()) {
                renderClients(allClients);
            } else {
                String kw = n.trim().toLowerCase();
                List<User> filtered = allClients.stream()
                    .filter(u -> u.getFullName().toLowerCase().contains(kw)
                        || u.getEmail().toLowerCase().contains(kw))
                    .toList();
                renderClients(filtered);
            }
        });

        Platform.runLater(() -> {
            clientList.getScene().getRoot().setOnMousePressed(e -> {
                x = e.getSceneX(); y = e.getSceneY();
            });
            clientList.getScene().getRoot().setOnMouseDragged(e -> {
                SceneRouter.getPrimaryStage().setX(e.getScreenX() - x);
                SceneRouter.getPrimaryStage().setY(e.getScreenY() - y);
            });
        });
    }

    private void renderClients(List<User> clients) {
        clientList.getChildren().clear();
        countLabel.setText(clients.size() + " client(s)");

        if (clients.isEmpty()) {
            Label empty = new Label("Aucun client trouvé.");
            empty.setStyle("-fx-text-fill: #B7C3D7; -fx-font-size: 13px; -fx-padding: 20;");
            clientList.getChildren().add(empty);
            return;
        }

        for (User client : clients) {
            HBox row = new HBox();
            row.setSpacing(0);
            row.setPadding(new Insets(12, 20, 12, 20));
            row.setStyle("-fx-background-color: #05071F; -fx-background-radius: 6;");

            // Nombre de réservations du client
            int nbReservations = reservationDAO.findByClientId(client.getId()).size();

            Label idLabel    = styledLabel("#" + client.getId(), "#B7C3D7", 50);
            Label nameLabel  = styledLabel(client.getFullName(), "#e7e5e5", 200);
            Label emailLabel = styledLabel(client.getEmail(), "#B7C3D7", 230);
            Label phoneLabel = styledLabel(
                client.getPhone() != null && !client.getPhone().isBlank()
                    ? client.getPhone() : "—", "#B7C3D7", 150);
            Label dateLabel  = styledLabel(
                client.getCreatedAt() != null
                    ? client.getCreatedAt().toLocalDate().toString() : "—",
                "#475569", 130);
            Label resLabel   = styledLabel(
                String.valueOf(nbReservations),
                nbReservations > 0 ? "#26bfbc" : "#475569", 80);

            row.getChildren().addAll(idLabel, nameLabel, emailLabel,
                phoneLabel, dateLabel, resLabel);

            // Hover
            row.setOnMouseEntered(e -> row.setStyle(
                "-fx-background-color: #0d1b2a; -fx-background-radius: 6;"));
            row.setOnMouseExited(e -> row.setStyle(
                "-fx-background-color: #05071F; -fx-background-radius: 6;"));

            clientList.getChildren().add(row);
        }
    }

    private Label styledLabel(String text, String color, double width) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 11px;");
        l.setPrefWidth(width);
        return l;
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