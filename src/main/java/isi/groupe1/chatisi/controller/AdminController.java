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

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;
import java.util.List;

public class AdminController {

    @FXML
    private TableView<User> userTable;

    @FXML
    private TableColumn<User, String> usernameCol;

    @FXML
    private TableColumn<User, String> statusCol;

    @FXML
    private TableColumn<User, String> validationCol;

    @FXML
    private TableColumn<User, String> roleCol;

    @FXML
    private Button validerBtn;

    @FXML
    private Button refuserBtn;

    private ObservableList<User> utilisateurs = FXCollections.observableArrayList();
    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("maPU");
    private Long adminId = 1L; // ID de l'admin connecté

    @FXML
    public void initialize() {
        // Lier les colonnes avec gestion des nulls
        usernameCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getUsername() != null ? data.getValue().getUsername() : "UNKNOWN"
        ));

        statusCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getUserStatus() != null ? data.getValue().getUserStatus().name() : "UNKNOWN"
        ));

        validationCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getValidatonStatus() != null ? data.getValue().getValidatonStatus().name() : "UNKNOWN"
        ));

        roleCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getRole() != null ? data.getValue().getRole().name() : "UNKNOWN"
        ));

        userTable.setItems(utilisateurs);
        refreshTable();

        validerBtn.setOnAction(e -> {
            User selected = userTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                validerUtilisateur(adminId, selected.getId());
                refreshTable();
            }
        });

        refuserBtn.setOnAction(e -> {
            User selected = userTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                refuserUtilisateur(adminId, selected.getId());
                refreshTable();
            }
        });
    }

    private void refreshTable() {
        utilisateurs.clear();
        utilisateurs.addAll(getUtilisateursEnAttente());
    }

    private List<User> getUtilisateursEnAttente() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT u FROM User u WHERE u.validatonStatus = :status", User.class)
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
            if (u != null) u.setValidatonStatus(ValidatonStatus.VALIDER);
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
            if (u != null) u.setValidatonStatus(ValidatonStatus.REFUSER);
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