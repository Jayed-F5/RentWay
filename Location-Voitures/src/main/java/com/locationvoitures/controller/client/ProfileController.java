package com.locationvoitures.controller.client;

import com.locationvoitures.dao.UserDAO;
import com.locationvoitures.model.User;
import com.locationvoitures.util.AlertHelper;
import com.locationvoitures.util.SceneRouter;
import com.locationvoitures.util.SessionManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.mindrot.jbcrypt.BCrypt;

public class ProfileController {

    @FXML private Label welcomeLabel;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private Label infoMessage;
    @FXML private Label infoError;
    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label pwMessage;
    @FXML private Label pwError;

    private final UserDAO userDAO = new UserDAO();
    private User currentUser;
    private double x = 0, y = 0;

    @FXML
    public void initialize() {
        currentUser = SessionManager.getInstance().getUser();
        if (currentUser == null) {
            SceneRouter.navigate("auth/login.fxml");
            return;
        }

        welcomeLabel.setText(currentUser.getFullName());
        fullNameField.setText(currentUser.getFullName());
        emailField.setText(currentUser.getEmail());
        phoneField.setText(currentUser.getPhone() != null ? currentUser.getPhone() : "");

        infoMessage.setText("");
        infoError.setText("");
        pwMessage.setText("");
        pwError.setText("");

        Platform.runLater(() -> {
            fullNameField.getScene().getRoot().setOnMousePressed(e -> {
                x = e.getSceneX(); y = e.getSceneY();
            });
            fullNameField.getScene().getRoot().setOnMouseDragged(e -> {
                SceneRouter.getPrimaryStage().setX(e.getScreenX() - x);
                SceneRouter.getPrimaryStage().setY(e.getScreenY() - y);
            });
        });
    }

    @FXML
    private void handleSaveInfo() {
        infoMessage.setText("");
        infoError.setText("");

        String fullName = fullNameField.getText().trim();
        String email    = emailField.getText().trim().toLowerCase();
        String phone    = phoneField.getText().trim();

        if (fullName.isBlank() || email.isBlank()) {
            infoError.setText("Le nom et l'email sont obligatoires.");
            return;
        }
        if (!email.contains("@")) {
            infoError.setText("Email invalide.");
            return;
        }

        User existing = userDAO.findByEmail(email);
        if (existing != null && existing.getId() != currentUser.getId()) {
            infoError.setText("Cet email est déjà utilisé par un autre compte.");
            return;
        }

        currentUser.setFullName(fullName);
        currentUser.setEmail(email);
        currentUser.setPhone(phone);

        boolean success = userDAO.update(currentUser);
        if (success) {
            SessionManager.getInstance().setUser(currentUser);
            welcomeLabel.setText(currentUser.getFullName());
            infoMessage.setText("✓ Informations mises à jour avec succès.");
        } else {
            infoError.setText("Erreur lors de la mise à jour.");
        }
    }

    @FXML
    private void handleChangePassword() {
        pwMessage.setText("");
        pwError.setText("");

        String current = currentPasswordField.getText();
        String newPw   = newPasswordField.getText();
        String confirm = confirmPasswordField.getText();

        if (current.isBlank() || newPw.isBlank() || confirm.isBlank()) {
            pwError.setText("Veuillez remplir tous les champs.");
            return;
        }

        User freshUser = userDAO.findById(currentUser.getId());
        if (!BCrypt.checkpw(current, freshUser.getPassword())) {
            pwError.setText("Mot de passe actuel incorrect.");
            return;
        }
        if (newPw.length() < 6) {
            pwError.setText("Le nouveau mot de passe doit contenir au moins 6 caractères.");
            return;
        }
        if (!newPw.equals(confirm)) {
            pwError.setText("Les mots de passe ne correspondent pas.");
            return;
        }

        currentUser.setPassword(BCrypt.hashpw(newPw, BCrypt.gensalt()));
        boolean success = userDAO.update(currentUser);

        if (success) {
            currentPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
            pwMessage.setText("✓ Mot de passe changé avec succès.");
        } else {
            pwError.setText("Erreur lors du changement de mot de passe.");
        }
    }

    @FXML private void showDashboard() { SceneRouter.navigate("client/client_dashboard.fxml"); }
    @FXML private void showCars() { SceneRouter.navigate("client/car_list.fxml"); }
    @FXML private void showReservations() { SceneRouter.navigate("client/my_reservations.fxml"); }
    @FXML private void showProfile() { SceneRouter.navigate("client/profile.fxml"); } // ← AJOUTÉ

    @FXML private void handleLogout() {
        boolean confirm = AlertHelper.showConfirm("Déconnexion",
            "Voulez-vous vraiment vous déconnecter ?");
        if (confirm) {
            SessionManager.getInstance().logout();
            SceneRouter.navigate("auth/login.fxml");
        }
    }

    @FXML private void handleClose() { SceneRouter.getPrimaryStage().close(); }
    @FXML private void handleMinimize() { SceneRouter.getPrimaryStage().setIconified(true); }
}