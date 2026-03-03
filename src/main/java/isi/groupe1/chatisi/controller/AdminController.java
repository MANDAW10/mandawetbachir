package isi.groupe1.chatisi.controller;

import isi.groupe1.chatisi.enumeration.RoleStatus;
import isi.groupe1.chatisi.enumeration.ValidatonStatus;
import isi.groupe1.chatisi.model.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.event.ActionEvent;
import javafx.application.Platform;
import isi.groupe1.chatisi.utils.ThemeManager;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;
import java.util.List;

public class AdminController {

    @FXML
    private VBox noeudPrincipal;

    @FXML
    private TableView<User> tableauUtilisateurs;

    @FXML
    private TableColumn<User, String> usernameCol;

    @FXML
    private TableColumn<User, String> statusCol;

    @FXML
    private TableColumn<User, String> validationCol;

    @FXML
    private TableColumn<User, String> roleCol;

    @FXML
    private Button boutonValider;

    @FXML
    private Button boutonRefuser;

    @FXML
    private Button boutonDeconnexion;

    private ObservableList<User> utilisateurs = FXCollections.observableArrayList();
    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("maPU");
    private Long adminId = 1L;

    @FXML
    public void initialize() {
        Platform.runLater(() -> {
            if (noeudPrincipal != null && noeudPrincipal.getScene() != null) {
                ThemeManager.applyTheme(noeudPrincipal.getScene());
            }
        });

        usernameCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getNomUtilisateur() != null ? data.getValue().getNomUtilisateur() : "UNKNOWN"
        ));

        statusCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getStatutUtilisateur() != null ? data.getValue().getStatutUtilisateur().name() : "UNKNOWN"
        ));

        validationCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getStatutValidation() != null ? data.getValue().getStatutValidation().name() : "UNKNOWN"
        ));

        roleCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getRole() != null ? data.getValue().getRole().name() : "UNKNOWN"
        ));

        tableauUtilisateurs.setItems(utilisateurs);
        refreshTable();

        boutonValider.setOnAction(e -> {
            User selected = tableauUtilisateurs.getSelectionModel().getSelectedItem();
            if (selected != null) {
                validerUtilisateur(adminId, selected.getId());
                refreshTable();
            }
        });

        boutonRefuser.setOnAction(e -> {
            User selected = tableauUtilisateurs.getSelectionModel().getSelectedItem();
            if (selected != null) {
                refuserUtilisateur(adminId, selected.getId());
                refreshTable();
            }
        });

        boutonDeconnexion.setOnAction(e -> {
            deconnecterAdmin();
        });
    }

    @FXML
    public void toggleTheme(ActionEvent event) {
        if (noeudPrincipal != null && noeudPrincipal.getScene() != null) {
            ThemeManager.toggleTheme(noeudPrincipal.getScene());
        }
    }

    private void deconnecterAdmin() {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            User admin = em.find(User.class, adminId);
            if (admin != null) {
                admin.setEnLigne(false);
            }
            em.getTransaction().commit();

            javafx.stage.Stage stage = (javafx.stage.Stage) boutonDeconnexion.getScene().getWindow();
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/isi/groupe1/chatisi/Login.fxml"));
            javafx.scene.Parent root = loader.load();
            stage.setScene(new javafx.scene.Scene(root));
            stage.setTitle("Login");
            stage.setMaximized(true);

        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert("Erreur", "Impossible de se déconnecter.");
        } finally {
            em.close();
        }
    }

    private void refreshTable() {
        utilisateurs.clear();
        utilisateurs.addAll(getUtilisateursEnAttente());
    }

    private List<User> getUtilisateursEnAttente() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT u FROM User u WHERE u.statutValidation = :status", User.class)
                    .setParameter("status", ValidatonStatus.EN_ATTENTE)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    private void validerUtilisateur(Long adminId, Long userId) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            User admin = em.find(User.class, adminId);
            if (admin == null || admin.getRole() != RoleStatus.ADMIN) {
                showAlert("Erreur", "Seul un administrateur peut valider !");
                return;
            }
            tx.begin();
            User u = em.find(User.class, userId);
            if (u != null) u.setStatutValidation(ValidatonStatus.VALIDER);
            em.merge(u);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    private void refuserUtilisateur(Long adminId, Long userId) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            User admin = em.find(User.class, adminId);
            if (admin == null || admin.getRole() != RoleStatus.ADMIN) {
                showAlert("Erreur", "Seul un administrateur peut refuser !");
                return;
            }
            tx.begin();
            User u = em.find(User.class, userId);
            if (u != null) u.setStatutValidation(ValidatonStatus.REFUSER);
            em.merge(u);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            em.close();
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
