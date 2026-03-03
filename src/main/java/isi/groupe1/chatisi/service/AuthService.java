package isi.groupe1.chatisi.service;

import isi.groupe1.chatisi.enumeration.RoleStatus;
import isi.groupe1.chatisi.enumeration.ValidatonStatus;
import isi.groupe1.chatisi.model.User;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import isi.groupe1.chatisi.utils.PasswordUtil;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.NoResultException;
import javax.persistence.Persistence;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class AuthService {

    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("maPU");

    public void connexion(String username, String password, Stage stage) {
        EntityManager em = emf.createEntityManager();
        try {
            User user = em.createQuery(
                            "SELECT u FROM User u WHERE u.nomUtilisateur = :username AND u.motDePasse = :password",
                            User.class)
                    .setParameter("username", username)
                    .setParameter("password", PasswordUtil.hashPassword(password))
                    .getSingleResult();

            if (user.getStatutValidation() != ValidatonStatus.VALIDER) {
                System.out.println("Votre compte n'est pas encore validé par l'admin.");
                return;
            }

            if (user.getRole() == RoleStatus.ADMIN) {
                Parent root = FXMLLoader.load(getClass().getResource("/fxml/admin.fxml"));
                stage.setScene(new Scene(root));
                stage.setTitle("Interface Admin");
            } else {
                // Redirige vers interface utilisateur normale
                Parent root = FXMLLoader.load(getClass().getResource("/fxml/user.fxml"));
                stage.setScene(new Scene(root));
                stage.setTitle("Interface Utilisateur");

                new Thread(() -> {
                    try {
                        Socket socket = new Socket("localhost", 5000);
                        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                        // Thread pour recevoir les messages
                        new Thread(() -> {
                            String msg;
                            try {
                                while ((msg = in.readLine()) != null) {
                                    System.out.println("Message reçu : " + msg);
                                }
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }).start();

                        System.out.println(user.getNomUtilisateur() + " vient de se connecter.");

                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }).start();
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
