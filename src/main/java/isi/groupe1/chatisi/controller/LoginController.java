package isi.groupe1.chatisi.controller;

import isi.groupe1.chatisi.model.User;
import isi.groupe1.chatisi.enumeration.RoleStatus;
import isi.groupe1.chatisi.enumeration.ValidatonStatus;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.NoResultException;
import javax.persistence.Persistence;

public class LoginController {

    public TextField usernameField;
    public PasswordField passwordField;

    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("maPU");

    /**
     * Méthode appelée lorsque l'utilisateur clique sur "Se connecter"
     */
    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs !");
            return;
        }

        EntityManager em = emf.createEntityManager();

        try {
            // Récupération de l'utilisateur dans la base
            User user = em.createQuery(
                            "SELECT u FROM User u WHERE u.username = :username AND u.password = :password", User.class)
                    .setParameter("username", username)
                    .setParameter("password", password)
                    .getSingleResult();

            // Vérifier si le compte est validé
            if (user.getValidatonStatus() != ValidatonStatus.VALIDER) {
                showAlert("Compte non validé", "Votre compte n'est pas encore validé par l'administrateur.");
                return;
            }

            // Récupération de la fenêtre actuelle
            Stage stage = (Stage) usernameField.getScene().getWindow();

            // Déterminer le FXML à charger en fonction du rôle
            String fxmlPath;
            String title;

            if (user.getRole() == RoleStatus.ADMIN) {
                fxmlPath = "/isi/groupe1/chatisi/Admin.fxml"; // Assure-toi que ce fichier existe
                title = "Interface Admin";
            } else {
                fxmlPath = "/isi/groupe1/chatisi/Chat.fxml"; // Assure-toi que ce fichier existe
                title = "Interface Utilisateur";
            }

            // Charger le FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            // Configurer la scène
            stage.setScene(new Scene(root));
            stage.setTitle(title);
            stage.setMaximized(true);

        } catch (NoResultException e) {
            showAlert("Erreur", "Nom d'utilisateur ou mot de passe incorrect.");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger l'interface. Vérifie les chemins FXML !");
        } finally {
            em.close();
        }
    }

    /**
     * Méthode pour aller sur la page d'inscription
     */
    public void goToRegister(ActionEvent event) {
        try {
            Stage stage = (Stage) usernameField.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/isi/groupe1/chatisi/Register.fxml"));
            Parent root = loader.load();
            stage.setScene(new Scene(root));
            stage.setTitle("Inscription");
            stage.setMaximized(false);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page d'inscription. Vérifie le chemin FXML !");
        }
    }

    /**
     * Affiche une alerte avec un message donné
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}