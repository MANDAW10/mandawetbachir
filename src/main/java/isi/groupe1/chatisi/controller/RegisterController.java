package isi.groupe1.chatisi.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import isi.groupe1.chatisi.enumeration.RoleStatus;
import isi.groupe1.chatisi.enumeration.ValidatonStatus;
import isi.groupe1.chatisi.model.User;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class RegisterController {

    public TextField usernameField;
    public TextField emailField;
    public PasswordField passwordField;
    public PasswordField confirmPasswordField;

    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("maPU");

    // Méthode appelée lors du clic sur "S'inscrire"
    public void handleRegister(ActionEvent event) {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();
        String confirmPassword = confirmPasswordField.getText().trim();

        // Vérification des champs
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs !");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showAlert("Erreur", "Les mots de passe ne correspondent pas !");
            return;
        }

        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            // Création de l'utilisateur avec statut non validé
            User user = new User();
            user.setUsername(username);
            user.setPassword(password); // Pour plus de sécurité : hasher le mot de passe
            user.setRole(RoleStatus.USER);
            user.setValidatonStatus(ValidatonStatus.EN_ATTENTE);

            em.persist(user);
            em.getTransaction().commit();

            showAlert("Succès", "Inscription réussie ! Votre compte sera validé par l'admin.");

            // Retour à la page login
            Stage stage = (Stage) usernameField.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/isi/groupe1/chatisi/Login.fxml"));
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.setMaximized(false);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de créer l'utilisateur. Il est peut-être déjà existant.");
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
        } finally {
            em.close();
        }
    }

    // Méthode appelée si l'utilisateur clique sur "Déjà un compte ? Se connecter"
    public void goToLogin(ActionEvent event) {
        try {
            Stage stage = (Stage) usernameField.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/isi/groupe1/chatisi/Login.fxml"));
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.setMaximized(false);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page Login.");
        }
    }

    // Méthode utilitaire pour afficher les alertes
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}