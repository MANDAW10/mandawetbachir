package isi.groupe1.chatisi.service;

import isi.groupe1.chatisi.enumeration.RoleStatus;
import isi.groupe1.chatisi.enumeration.ValidatonStatus;
import isi.groupe1.chatisi.model.User;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.NoResultException;
import javax.persistence.Persistence;

public class AuthService {

    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("maPU");

    public void connexion(String username, String password, Stage stage) {
        EntityManager em = emf.createEntityManager();
        try {
            User user = em.createQuery(
                            "SELECT u FROM User u WHERE u.username = :username AND u.password = :password",
                            User.class)
                    .setParameter("username", username)
                    .setParameter("password", password)
                    .getSingleResult();

            if (user.getValidatonStatus() != ValidatonStatus.VALIDER) {
                System.out.println("Votre compte n'est pas encore validé par l'admin.");
                return;
            }

            if (user.getRole() == RoleStatus.ADMIN) {
                // Redirige vers interface admin
                Parent root = FXMLLoader.load(getClass().getResource("/fxml/admin.fxml"));
                stage.setScene(new Scene(root));
                stage.setTitle("Interface Admin");
            } else {
                // Redirige vers interface utilisateur normale
                Parent root = FXMLLoader.load(getClass().getResource("/fxml/user.fxml"));
                stage.setScene(new Scene(root));
                stage.setTitle("Interface Utilisateur");
            }

        } catch (NoResultException e) {
            System.out.println("Username ou mot de passe incorrect.");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}