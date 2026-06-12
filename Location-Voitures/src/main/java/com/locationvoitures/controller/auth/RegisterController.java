package com.locationvoitures.controller.auth;

import com.locationvoitures.service.AuthService;
import com.locationvoitures.util.AlertHelper;
import com.locationvoitures.util.SceneRouter;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;

public class RegisterController {

    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;

    private final AuthService authService = new AuthService();
    private double x = 0, y = 0;

  @FXML
public void initialize() {
    Platform.runLater(() -> {
        fullNameField.getScene().getRoot().setOnMousePressed(e -> {
            x = e.getSceneX();
            y = e.getSceneY();
        });
        fullNameField.getScene().getRoot().setOnMouseDragged(e -> {
            SceneRouter.getPrimaryStage().setX(e.getScreenX() - x);
            SceneRouter.getPrimaryStage().setY(e.getScreenY() - y);
        });
    });
}

    @FXML
    private void handleRegister() {
        String fullName = fullNameField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (fullName.isBlank() || email.isBlank() || password.isBlank()) {
            errorLabel.setText("Veuillez remplir tous les champs obligatoires.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            errorLabel.setText("Les mots de passe ne correspondent pas.");
            return;
        }

        if (password.length() < 6) {
            errorLabel.setText("Le mot de passe doit contenir au moins 6 caractères.");
            return;
        }

        boolean success = authService.register(fullName, email, phone, password);

        if (!success) {
            errorLabel.setText("Cet email est déjà utilisé.");
            return;
        }

        AlertHelper.showInfo("Compte créé", "Votre compte a été créé avec succès !");
        SceneRouter.navigate("auth/login.fxml");
    }

    @FXML private void goToLogin() { SceneRouter.navigate("auth/login.fxml"); }

    @FXML private void handleClose() { SceneRouter.getPrimaryStage().close(); }

    @FXML private void handleMinimize() { SceneRouter.getPrimaryStage().setIconified(true); }
}