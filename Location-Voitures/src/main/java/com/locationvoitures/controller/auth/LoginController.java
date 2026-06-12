package com.locationvoitures.controller.auth;

import com.locationvoitures.model.User;
import com.locationvoitures.service.AuthService;
import com.locationvoitures.util.SceneRouter;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final AuthService authService = new AuthService();
    private double x = 0, y = 0;

    @FXML
    public void initialize() {
        Platform.runLater(() -> {
            emailField.getScene().getRoot().setOnMousePressed(e -> {
                x = e.getSceneX();
                y = e.getSceneY();
            });
            emailField.getScene().getRoot().setOnMouseDragged(e -> {
                SceneRouter.getPrimaryStage().setX(e.getScreenX() - x);
                SceneRouter.getPrimaryStage().setY(e.getScreenY() - y);
            });
        });
}

    @FXML
    private void handleLogin() {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email.isBlank() || password.isBlank()) {
            errorLabel.setText("Veuillez remplir tous les champs.");
            return;
        }

        User user = authService.login(email, password);

        if (user == null) {
            errorLabel.setText("Email ou mot de passe incorrect.");
            return;
        }

        if (user.getRole().equals("ADMIN")) {
            SceneRouter.navigate("admin/admin_dashboard.fxml");
        } else {
            SceneRouter.navigate("client/client_dashboard.fxml");
        }
    }

    @FXML
    private void goToRegister() {
        SceneRouter.navigate("auth/register.fxml");
    }

    @FXML
    private void closeApp() {
        SceneRouter.getPrimaryStage().close();
    }
    @FXML
    private void handleMinimize() {
        SceneRouter.getPrimaryStage().setIconified(true);
}
@FXML private void handleClose() { SceneRouter.getPrimaryStage().close(); }
}