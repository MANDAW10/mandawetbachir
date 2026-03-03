package isi.groupe1.chatisi.controller;

import isi.groupe1.chatisi.enumeration.RoleStatus;
import isi.groupe1.chatisi.enumeration.ValidatonStatus;
import isi.groupe1.chatisi.model.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import isi.groupe1.chatisi.utils.ThemeManager;
import isi.groupe1.chatisi.utils.PasswordUtil;
import javafx.scene.layout.HBox;
import javafx.fxml.FXML;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class RegisterController {

    @FXML
    private HBox noeudPrincipal;

    @FXML
    public TextField champNomUtilisateur;
    @FXML
    public TextField champEmail;
    @FXML
    public PasswordField champMotDePasse;
    @FXML
    public PasswordField champConfirmationMotDePasse;

    @FXML
    public void initialize() {
        javafx.application.Platform.runLater(() -> {
            if (noeudPrincipal != null && noeudPrincipal.getScene() != null) {
                ThemeManager.applyTheme(noeudPrincipal.getScene());
            }
        });
    }

    @FXML
    public void toggleTheme(ActionEvent event) {
        if (noeudPrincipal != null && noeudPrincipal.getScene() != null) {
            ThemeManager.toggleTheme(noeudPrincipal.getScene());
        }
    }

    private final EntityManagerFactory emf = Persistence.createEntityManagerFactory("maPU");

    public void handleRegister(ActionEvent event) {
        String username = champNomUtilisateur.getText().trim();
        String email = champEmail.getText().trim();
        String password = champMotDePasse.getText().trim();
        String confirmPassword = champConfirmationMotDePasse.getText().trim();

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
            // Check if user already exists
            long count = em.createQuery("SELECT COUNT(u) FROM User u WHERE u.nomUtilisateur = :username", Long.class)
                    .setParameter("username", username)
                    .getSingleResult();
            
            if (count > 0) {
                showAlert("Erreur", "Le nom d'utilisateur '" + username + "' est deja pris ! Veuillez en choisir un autre.");
                return;
            }

            em.getTransaction().begin();
            User user = new User();
            user.setNomUtilisateur(username);
            user.setMotDePasse(PasswordUtil.hashPassword(password));
            user.setRole(RoleStatus.USER);
            user.setStatutValidation(ValidatonStatus.EN_ATTENTE);
            em.persist(user);
            em.getTransaction().commit();

            showAlert("Succès", "Inscription réussie ! Votre compte sera validé par l'admin.");

            Stage stage = (Stage) champNomUtilisateur.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/isi/groupe1/chatisi/Login.fxml"));
            Parent root = loader.load();
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.setMaximized(true);

        } catch (Exception e) {
            showAlert("Erreur", "Impossible de créer l'utilisateur suite à une erreur inattendue.");
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
        } finally {
            em.close();
        }
    }

    public void goToLogin(ActionEvent event) {
        try {
            Stage stage = (Stage) champNomUtilisateur.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/isi/groupe1/chatisi/Login.fxml"));
            Parent root = loader.load();
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.setMaximized(true);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page Login.");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
