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
import javafx.scene.layout.HBox;
import javafx.fxml.FXML;

import isi.groupe1.chatisi.utils.ThemeManager;
import isi.groupe1.chatisi.utils.PasswordUtil;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.NoResultException;
import javax.persistence.Persistence;
import java.util.List;

public class LoginController {

    @FXML
    private HBox noeudPrincipal;

    @FXML
    public TextField champNomUtilisateur;
    
    @FXML
    public PasswordField champMotDePasse;

    @FXML
    public void initialize() {
        javafx.application.Platform.runLater(() -> {
            ThemeManager.applyTheme(noeudPrincipal.getScene());
        });
    }

    @FXML
    public void toggleTheme(ActionEvent event) {
        ThemeManager.toggleTheme(noeudPrincipal.getScene());
    }

    private final EntityManagerFactory emf = Persistence.createEntityManagerFactory("maPU");

    public void handleLogin(ActionEvent event) {
        String username = champNomUtilisateur.getText().trim();
        String password = champMotDePasse.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs !");
            return;
        }

        EntityManager em = emf.createEntityManager();
        try {
            User user = em.createQuery(
                            "SELECT u FROM User u WHERE u.nomUtilisateur = :username AND u.motDePasse = :password", User.class)
                    .setParameter("username", username)
                    .setParameter("password", PasswordUtil.hashPassword(password))
                    .getSingleResult();

            if (user.getStatutValidation() != ValidatonStatus.VALIDER) {
                showAlert("Compte non validé", "Votre compte n'est pas encore validé par l'administrateur.");
                return;
            }

            if (user.estEnLigne()) {
                showAlert("Erreur", "Cet utilisateur est déja connecté");
                return;
            }

            em.getTransaction().begin();
            user.setEnLigne(true);
            em.getTransaction().commit();

            Stage stage = (Stage) champNomUtilisateur.getScene().getWindow();
            String fxmlPath = (user.getRole() == RoleStatus.ADMIN) ? "/isi/groupe1/chatisi/Admin.fxml" : "/isi/groupe1/chatisi/Chat.fxml";
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            if (user.getRole() != RoleStatus.ADMIN) {
                ChatController chatController = loader.getController();
                List<User> validatedUsers = em.createQuery(
                        "SELECT u FROM User u WHERE u.statutValidation = :status", User.class)
                    .setParameter("status", ValidatonStatus.VALIDER)
                    .getResultList();
                chatController.startClient("localhost", 5000, user, validatedUsers);
            }

            stage.setScene(new Scene(root));
            stage.setTitle(user.getRole() == RoleStatus.ADMIN ? "Admin" : "Chat");
            stage.setMaximized(true);

        } catch (NoResultException e) {
            showAlert("Erreur", "Nom d'utilisateur ou mot de passe incorrect.");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger l'interface.");
        } finally {
            em.close();
        }
    }

    public void goToRegister(ActionEvent event) {
        try {
            Stage stage = (Stage) champNomUtilisateur.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/isi/groupe1/chatisi/Register.fxml"));
            Parent root = loader.load();
            stage.setScene(new Scene(root));
            stage.setTitle("Inscription");
            stage.setMaximized(true);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page d'inscription.");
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
